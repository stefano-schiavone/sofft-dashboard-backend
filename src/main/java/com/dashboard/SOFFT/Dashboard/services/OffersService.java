package com.dashboard.SOFFT.Dashboard.services;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IOffersService;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;

@Service
@RequiredArgsConstructor
public class OffersService implements IOffersService {

    private final SalesOfferRepository repo;

    // list of paginated latest offers
    @Override
    public List<OfferRowDto> listLatest(int limit, int offset) {
        List<Object[]> raw = repo.findLatestOffers(limit);
        List<OfferRowDto> out = new ArrayList<>();

        int to = Math.min(raw.size(), offset + limit);

        for (int i = offset; i < to; i++) {
            Object[] r = raw.get(i);

            String uuid = safeCast(r[0], String.class);
            String referenceId = safeCast(r[1], String.class);
            String customerName = safeCast(r[2], String.class);
            String salesPersonName = safeCast(r[3], String.class);
            Integer status = safeCastNumber(r[4]) != null ? safeCastNumber(r[4]).intValue() : null;

            LocalDateTime expiresAt = null;
            if (r[5] instanceof Timestamp ts) expiresAt = ts.toLocalDateTime();

            BigDecimal totalValue = toBigDecimal(r[6]);
            String currency = safeCast(r[7], String.class);

            out.add(new OfferRowDto(uuid, referenceId, customerName, salesPersonName,
                    status, expiresAt, totalValue.doubleValue(), currency));
        }

        return out;
    }

    
    // Calculate KPI metrics
    @Override
    public OffersKpiDto getKpis() {
        BigDecimal acceptedValue = toBigDecimal(repo.sumAcceptedLast30Days());
        Long sent = coalesce(repo.countSentLast30Days(), 0L);
        Long accepted = coalesce(repo.countAcceptedLast30Days(), 0L);

        // conversion rate, so it cannot be devided by 0
        double conversionRate = sent == 0 ? 0d : (accepted * 100.0 / sent);

        Double avgClose = repo.avgDaysToCloseAccepted();
        Integer avgCloseInt = avgClose == null ? null : (int) Math.round(avgClose);

        // top sales rep (30 days)
        String topRep = null;
        BigDecimal topRepValue = BigDecimal.ZERO;
        List<Object[]> topRows = repo.topSalesRepAcceptedLast30d();
        if (!topRows.isEmpty()) {
            topRep = safeCast(topRows.get(0)[0], String.class);
            topRepValue = toBigDecimal(topRows.get(0)[1]);
        }

        return new OffersKpiDto(
                acceptedValue.doubleValue(),
                sent,
                conversionRate,
                avgCloseInt,
                topRep,
                topRepValue.doubleValue()
        );
    }

    
    // revenue grouped by Sales Rep (last 30 days)
    @Override
    public List<SalesRepRevenueDto> revenueBySalesRepLast30d() {
        List<Object[]> rows = repo.revenueBySalesRepLast30d();
        List<SalesRepRevenueDto> out = new ArrayList<>();

        for (Object[] r : rows) {
            String name = safeCast(r[0], String.class);
            BigDecimal total = toBigDecimal(r[1]);
            out.add(new SalesRepRevenueDto(name, total.doubleValue()));
        }

        return out;
    }


    //sent vs accepted (last 6 months)
    @Override
    public List<MonthSentAcceptedDto> sentVsAcceptedLast6Months() {
        List<Object[]> rows = repo.sentVsAcceptedLast6Months();
        List<MonthSentAcceptedDto> out = new ArrayList<>();

        for (Object[] r : rows) {
            String month = safeCast(r[0], String.class);
            Long sent = safeCastNumber(r[1]) != null ? safeCastNumber(r[1]).longValue() : 0L;
            Long accepted = safeCastNumber(r[2]) != null ? safeCastNumber(r[2]).longValue() : 0L;
            out.add(new MonthSentAcceptedDto(month, sent, accepted));
        }

        return out;
    }

    // helper that handle null values
    private static <T> T coalesce(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }

    // helper that safe type casting
    @SuppressWarnings("unchecked")
    private static <T> T safeCast(Object value, Class<T> type) {
        if (type.isInstance(value)) return (T) value;
        return null;
    }

    // helper that convert any numeric type safely
    private static Number safeCastNumber(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return (Number) value;
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    // helper that convert object → bigdecimal safely
    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal bd) return bd;
        if (value instanceof Number num) return BigDecimal.valueOf(num.doubleValue());
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
