package main.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.dto.params.BaseStatsParams;
import main.dto.params.MerchantRiskParams;
import main.dto.params.RuleMatchParams;
import main.dto.params.TimeseriesParams;
import main.dto.stats.*;
import main.service.StatsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public StatsOverviewResponse getOverview(@Valid BaseStatsParams params) {
        return statsService.getOverview(params.getFrom(), params.getTo(), params.getTimezone());
    }

    @GetMapping("/transactions/timeseries")
    @PreAuthorize("hasRole('ADMIN')")
    public TimeseriesResponse getTimeseries(@Valid TimeseriesParams params) {
        return statsService.getTimeseries(
                params.getFrom(),
                params.getTo(),
                params.getGroupBy(),
                params.getTimezone(),
                params.getChannel() != null ? params.getChannel().name() : null
        );
    }

    @GetMapping("/rules/matches")
    @PreAuthorize("hasRole('ADMIN')")
    public RuleMatchStatsResponse getRuleMatches(@Valid RuleMatchParams params) {
        return statsService.getRuleMatches(params);
    }

    @GetMapping("/merchants/risk")
    @PreAuthorize("hasRole('ADMIN')")
    public MerchantRiskStatsResponse getMerchantsRisk(@Valid MerchantRiskParams params) {
        return statsService.getMerchantsRisk(params);
    }

    @GetMapping("/users/{id}/risk-profile")
    public UserRiskProfileResponse getUserRiskProfile(
            @PathVariable UUID id,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return statsService.getUserRiskProfile(id, currentUserId, role);
    }
}
