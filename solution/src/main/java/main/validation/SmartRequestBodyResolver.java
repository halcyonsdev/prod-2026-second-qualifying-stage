package main.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.SmartValidator;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SmartRequestBodyResolver implements HandlerMethodArgumentResolver {

    private final ObjectMapper objectMapper;
    private final SmartValidator validator;

    @Override
    public boolean supportsParameter(@NonNull MethodParameter parameter) {
        return parameter.hasParameterAnnotation(ValidBody.class);
    }

    @Override
    public Object resolveArgument(
            @NonNull MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            @NonNull NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) throws Exception {

        HttpServletRequest servletRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        Class<?> targetClass = parameter.getParameterType();

        Map<String, Object> payload;
        try {
            payload = objectMapper.readValue(servletRequest.getInputStream(), Map.class);
        } catch (MismatchedInputException e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Тело запроса не может быть пустым");
        }

        Object target = targetClass.getDeclaredConstructor().newInstance();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, targetClass.getSimpleName());

        boolean isAdmin = servletRequest.isUserInRole("ADMIN");

        for (Field field : targetClass.getDeclaredFields()) {
            field.setAccessible(true);
            String name = field.getName();

            boolean isRequired = false;
            String message = "поле обязательно для заполнения";
            boolean allowNull = true;

            if (field.isAnnotationPresent(JsonRequired.class)) {
                JsonRequired ann = field.getAnnotation(JsonRequired.class);
                isRequired = true;
                allowNull = ann.allowNull();
                message = ann.message();
            } else if (field.isAnnotationPresent(JsonAdminRequired.class) && isAdmin) {
                JsonAdminRequired ann = field.getAnnotation(JsonAdminRequired.class);
                isRequired = true;
                allowNull = ann.allowNull();
                message = ann.message();
            }

            if (isRequired) {
                if (payload == null || !payload.containsKey(name)) {
                    bindingResult.addError(new FieldError(targetClass.getSimpleName(), name, null, true, new String[]{"missing"}, null, message));
                    continue;
                }

                if (!allowNull && payload.get(name) == null) {
                    bindingResult.addError(new FieldError(targetClass.getSimpleName(), name, null, true, new String[]{"notNull"}, null, "значение не может быть null"));
                    continue;
                }
            }

            if (payload != null && payload.containsKey(name)) {
                Object rawValue = payload.get(name);
                try {
                    if (field.getType().equals(JsonNullable.class)) {
                        Class<?> innerType = (Class<?>) ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
                        Object convertedValue = (rawValue == null) ? null : objectMapper.convertValue(rawValue, innerType);
                        field.set(target, JsonNullable.of(convertedValue));
                    } else {
                        Object convertedValue = (rawValue == null) ? null : objectMapper.convertValue(rawValue, field.getType());
                        field.set(target, convertedValue);
                    }
                } catch (Exception e) {
                    bindingResult.addError(new FieldError(targetClass.getSimpleName(), name, rawValue, true, new String[]{"typeMismatch"}, null, "некорректный тип данных"));
                }
            }
        }

        validator.validate(target, bindingResult);

        if (bindingResult.hasErrors()) {
            throw new MethodArgumentNotValidException(parameter, bindingResult);
        }

        return target;
    }
}