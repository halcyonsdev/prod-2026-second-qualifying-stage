package main.repository;

import main.entity.Transaction;
import main.repository.projection.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

    @Query(value = """
            SELECT
                merchant_id as merchantId,
                merchant_category_code as mcc,
                COUNT(*) as txCount,
                COALESCE(SUM(amount), 0) as gmv,
                CAST(COUNT(CASE WHEN status = 'DECLINED' THEN 1 END) AS DOUBLE PRECISION)
                    / NULLIF(COUNT(*), 0) as declineRate
            FROM transactions
            WHERE timestamp >= :from AND timestamp < :to
            GROUP BY merchant_id, merchant_category_code
            HAVING COUNT(*) > 0
            ORDER BY declineRate DESC, txCount DESC
            LIMIT 10
            """, nativeQuery = true)
    List<MerchantRiskProjection> findTopRiskMerchants(Instant from, Instant to);

    @Query(value = """
        SELECT
            COUNT(*) as volume,
            COALESCE(SUM(amount), 0) as gmv,
            COUNT(CASE WHEN status = 'APPROVED' THEN 1 END) as approvedCount
        FROM transactions
        WHERE timestamp >= :from AND timestamp < :to
        """, nativeQuery = true)
    TotalStatsProjection getTotalStats(Instant from, Instant to);

    @Query(value = """
        SELECT
            (date_trunc(:groupBy, timestamp AT TIME ZONE :tz) AT TIME ZONE :tz) as bucketStart,
            COUNT(*) as txCount,
            COALESCE(SUM(amount), 0) as gmv,
            CAST(COUNT(CASE WHEN status = 'APPROVED' THEN 1 END) AS DOUBLE PRECISION)
                / NULLIF(COUNT(*), 0) as approvalRate,
            CAST(COUNT(CASE WHEN status = 'DECLINED' THEN 1 END) AS DOUBLE PRECISION)
                / NULLIF(COUNT(*), 0) as declineRate
        FROM transactions AS t
        WHERE timestamp >= :from AND timestamp < :to
          AND (:channel IS NULL OR t.channel = CAST(:channel AS text))
        GROUP BY bucketStart
        ORDER BY bucketStart ASC
        """, nativeQuery = true)
    List<TimeseriesProjection> getTimeseries(
            @Param("groupBy") String groupBy,
            @Param("tz") String tz,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("channel") String channel
    );

    @Query(value = """
        SELECT
            rr.rule_id as ruleId,
            rr.rule_name as ruleName,
            COUNT(*) as matches,
            COUNT(DISTINCT t.user_id) as uniqueUsers,
            COUNT(DISTINCT t.merchant_id) as uniqueMerchants,
            CAST(COUNT(*) AS DOUBLE PRECISION) /
                NULLIF((SELECT COUNT(*) FROM transactions WHERE status = 'DECLINED' AND timestamp >= :from AND timestamp < :to), 0) as shareOfDeclines
        FROM transaction_rule_results rr
        JOIN transactions t ON rr.transaction_id = t.id
        WHERE rr.matched = true
          AND t.timestamp >= :from AND t.timestamp < :to
        GROUP BY rr.rule_id, rr.rule_name
        ORDER BY matches DESC
        LIMIT :topLimit
        """, nativeQuery = true)
    List<RuleMatchProjection> getRuleMatchStats(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("topLimit") int topLimit
    );

    @Query(value = """
        SELECT
            merchant_id as merchantId,
            merchant_category_code as mcc,
            COUNT(*) as txCount,
            COALESCE(SUM(amount), 0) as gmv,
            CAST(COUNT(CASE WHEN status = 'DECLINED' THEN 1 END) AS DOUBLE PRECISION)
                / NULLIF(COUNT(*), 0) as declineRate
        FROM transactions
        WHERE timestamp >= :from AND timestamp < :to
          AND (:mcc IS NULL OR merchant_category_code = :mcc)
        GROUP BY merchant_id, merchant_category_code
        ORDER BY declineRate DESC, txCount DESC
        LIMIT :topLimit
        """, nativeQuery = true)
    List<MerchantRiskProjection> getMerchantsRiskStats(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("mcc") String mcc,
            @Param("topLimit") int topLimit
    );

    @Query(value = """
        SELECT
            COUNT(*) FILTER (WHERE timestamp >= NOW() - INTERVAL '24 hours') as txCount24h,
            COALESCE(SUM(amount) FILTER (WHERE timestamp >= NOW() - INTERVAL '24 hours'), 0) as gmv24h,
            COUNT(DISTINCT device_id) FILTER (WHERE timestamp >= NOW() - INTERVAL '24 hours') as distinctDevices24h,
            COUNT(DISTINCT ip_address) FILTER (WHERE timestamp >= NOW() - INTERVAL '24 hours') as distinctIps24h,
            COUNT(DISTINCT city) FILTER (WHERE timestamp >= NOW() - INTERVAL '24 hours') as distinctCities24h,
            CAST(COUNT(*) FILTER (WHERE status = 'DECLINED' AND timestamp >= NOW() - INTERVAL '30 days') AS DOUBLE PRECISION) /
                NULLIF(COUNT(*) FILTER (WHERE timestamp >= NOW() - INTERVAL '30 days'), 0) as declineRate30d,
            MAX(timestamp) as lastSeenAt
        FROM transactions
        WHERE user_id = :userId
        """, nativeQuery = true)
    UserRiskProjection getUserRiskProfile(@Param("userId") UUID userId);
}
