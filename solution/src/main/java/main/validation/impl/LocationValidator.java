package main.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import main.dto.transaction.TransactionRequest;
import main.validation.ValidLocation;

public class LocationValidator implements ConstraintValidator<ValidLocation, TransactionRequest.LocationDto> {

    @Override
    public boolean isValid(TransactionRequest.LocationDto value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean hasLat = value.getLatitude() != null;
        boolean hasLon = value.getLongitude() != null;

        if (hasLat != hasLon) {
            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("latitude")
                    .addConstraintViolation();
        }

        return hasLat == hasLon;
    }
}
