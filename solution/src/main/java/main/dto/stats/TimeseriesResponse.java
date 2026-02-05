package main.dto.stats;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class TimeseriesResponse {

    private List<Point> points;

    @Data
    @Builder
    public static class Point {

        private Instant bucketStart;
        private Long txCount;
        private BigDecimal gmv;
        private Double approvalRate;
        private Double declineRate;
    }
}
