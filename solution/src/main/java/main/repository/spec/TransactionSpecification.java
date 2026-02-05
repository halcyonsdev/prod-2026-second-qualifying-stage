package main.repository.spec;

import jakarta.persistence.criteria.Predicate;
import main.entity.Transaction;
import main.entity.support.TransactionStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionSpecification {

    public static Specification<Transaction> filter(
            UUID userId,
            TransactionStatus status,
            Boolean isFraud,
            Instant from,
            Instant to
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) predicates.add(cb.equal(root.get("userId"), userId));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (isFraud != null) predicates.add(cb.equal(root.get("isFraud"), isFraud));

            if (from != null) predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from));
            if (to != null) predicates.add(cb.lessThan(root.get("timestamp"), to));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
