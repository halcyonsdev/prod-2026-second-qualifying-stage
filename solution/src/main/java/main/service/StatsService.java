package main.service;

import lombok.RequiredArgsConstructor;
import main.dto.params.MerchantRiskParams;
import main.dto.params.RuleMatchParams;
import main.dto.stats.*;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import main.repository.TransactionRepository;
import main.repository.projection.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public StatsOverviewResponse getOverview(Instant from, Instant to, String timezone) {
        ZoneId zoneId = ZoneId.of(timezone);

        Instant finalTo = (to != null) ? to : Instant.now();
        Instant finalFrom = (from != null) ? from : calculateDefaultDate(finalTo, zoneId, 30);

        TotalStatsProjection totals = transactionRepository.getTotalStats(from, to);
        List<MerchantRiskProjection> merchants = transactionRepository.findTopRiskMerchants(from, to);

        return buildOverviewResponse(finalFrom, finalTo, totals, merchants);
    }

    private Instant calculateDefaultDate(Instant to, ZoneId zoneId, int daysBack) {
        return to.atZone(zoneId).minusDays(daysBack).truncatedTo(ChronoUnit.DAYS).toInstant();
    }

    private StatsOverviewResponse buildOverviewResponse(Instant from, Instant to, TotalStatsProjection totals, List<MerchantRiskProjection> merchants) {
        long volume = (totals != null && totals.getVolume() != null) ? totals.getVolume() : 0L;
        BigDecimal gmv = (totals != null && totals.getGmv() != null) ? totals.getGmv() : BigDecimal.ZERO;
        long approved = (totals != null && totals.getApprovedCount() != null) ? totals.getApprovedCount() : 0L;

        double approvalRate = volume > 0 ? (double) approved / volume : 0.0;

        return StatsOverviewResponse.builder()
                .from(from)
                .to(to)
                .volume(volume)
                .gmv(roundMoney(gmv))
                .approvalRate(round(approvalRate))
                .declineRate(round(volume > 0 ? 1.0 - approvalRate : 0.0))
                .topRiskMerchants(mapMerchants(merchants))
                .build();
    }

    private double round(Double value) {
        if (value == null || value.isNaN() || value.isInfinite()) return 0.0;
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal roundMoney(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private List<StatsOverviewResponse.TopMerchantDto> mapMerchants(List<MerchantRiskProjection> projections) {
        return projections.stream()
                .map(p -> StatsOverviewResponse.TopMerchantDto.builder()
                        .merchantId(p.getMerchantId())
                        .merchantCategoryCode(p.getMcc())
                        .txCount(p.getTxCount())
                        .gmv(p.getGmv())
                        .declineRate(round(p.getDeclineRate() != null ? p.getDeclineRate() : 0.0))
                        .build())
                .collect(Collectors.toList());
    }

    public TimeseriesResponse getTimeseries(Instant from, Instant to, String groupBy, String timezone, String channel) {
        ZoneId zoneId = ZoneId.of(timezone);

        Instant finalTo = (to != null) ? to : Instant.now();
        Instant finalFrom = (from != null) ? from : calculateDefaultDate(finalTo, zoneId, 7);

        List<TimeseriesProjection> results = transactionRepository.getTimeseries(
                groupBy.toLowerCase(),
                zoneId.getId(),
                finalFrom,
                finalTo,
                channel
        );

        return TimeseriesResponse.builder()
                .points(results.stream().map(this::mapToPoint).toList())
                .build();
    }

    private TimeseriesResponse.Point mapToPoint(TimeseriesProjection proj) {
        return TimeseriesResponse.Point.builder()
                .bucketStart(proj.getBucketStart())
                .txCount(proj.getTxCount() != null ? proj.getTxCount() : 0L)
                .gmv(roundMoney(proj.getGmv() != null ? proj.getGmv() : BigDecimal.ZERO))
                .approvalRate(round(proj.getApprovalRate() != null ? proj.getApprovalRate() : 0.0))
                .declineRate(round(proj.getDeclineRate() != null ? proj.getDeclineRate() : 0.0))
                .build();
    }

    public RuleMatchStatsResponse getRuleMatches(RuleMatchParams params) {
        ZoneId zoneId = ZoneId.of(params.getTimezone());

        Instant finalTo = (params.getTo() != null) ? params.getTo() : Instant.now();
        Instant finalFrom = (params.getFrom() != null) ? params.getFrom() : calculateDefaultDate(finalTo, zoneId, 30);

        List<RuleMatchProjection> results =
                transactionRepository.getRuleMatchStats(finalFrom, finalTo, params.getTop());

        List<RuleMatchStatsResponse.RuleMatchRow> items = results.stream()
                .map(p -> RuleMatchStatsResponse.RuleMatchRow.builder()
                        .ruleId(p.getRuleId())
                        .ruleName(p.getRuleName())
                        .matches(p.getMatches() != null ? p.getMatches() : 0L)
                        .uniqueUsers(p.getUniqueUsers() != null ? p.getUniqueUsers() : 0L)
                        .uniqueMerchants(p.getUniqueMerchants() != null ? p.getUniqueMerchants() : 0L)
                        .shareOfDeclines(round(p.getShareOfDeclines() != null ? p.getShareOfDeclines() : 0.0))
                        .build())
                .toList();

        return RuleMatchStatsResponse.builder()
                .items(items)
                .build();
    }

    public MerchantRiskStatsResponse getMerchantsRisk(MerchantRiskParams params) {
        ZoneId zoneId = ZoneId.of(params.getTimezone());

        Instant finalTo = (params.getTo() != null) ? params.getTo() : Instant.now();
        Instant finalFrom = (params.getFrom() != null) ? params.getFrom() : calculateDefaultDate(finalTo, zoneId, 30);

        List<MerchantRiskProjection> results = transactionRepository.getMerchantsRiskStats(
                finalFrom, finalTo, params.getMerchantCategoryCode(), params.getTop()
        );

        return MerchantRiskStatsResponse.builder()
                .items(mapMerchants(results))
                .build();
    }

    public UserRiskProfileResponse getUserRiskProfile(UUID userId, String currentUserId, String role) {
        boolean isAdmin = "ROLE_ADMIN".equals(role);
        if (!isAdmin && !userId.equals(UUID.fromString(currentUserId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Доступ к чужому риск-профилю запрещен");
        }

        userService.findEntityById(userId);

        UserRiskProjection proj = transactionRepository.getUserRiskProfile(userId);

        return UserRiskProfileResponse.builder()
                .userId(userId)
                .txCount_24h(proj.getTxCount24h() != null ? proj.getTxCount24h() : 0L)
                .gmv_24h(roundMoney(proj.getGmv24h() != null ? proj.getGmv24h() : BigDecimal.ZERO))
                .distinctDevices_24h(proj.getDistinctDevices24h() != null ? proj.getDistinctDevices24h() : 0L)
                .distinctCities_24h(proj.getDistinctCities24h() != null ? proj.getDistinctCities24h() : 0L)
                .distinctIps_24h(proj.getDistinctIps24h() != null ? proj.getDistinctIps24h() : 0L)
                .declineRate_30d(round(proj.getDeclineRate30d() != null ? proj.getDeclineRate30d() : 0.0))
                .lastSeenAt(proj.getLastSeenAt())
                .build();
    }
}
