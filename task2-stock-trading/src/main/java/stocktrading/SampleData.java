package stocktrading;

import java.math.BigDecimal;
import java.util.List;

/**
 * Fictional companies used to populate the simulated market.
 */
public final class SampleData {

    private SampleData() {
    }

    /** A fresh list of the 10 sample stocks at their starting prices. */
    public static List<Stock> stocks() {
        return List.of(
                new Stock("NOVA", "Nova Technologies", "Technology", new BigDecimal("1520.00"), 0.035),
                new Stock("BLUE", "Bluewave Software", "Technology", new BigDecimal("842.50"), 0.040),
                new Stock("GRNE", "GreenEarth Energy", "Energy", new BigDecimal("315.75"), 0.050),
                new Stock("SOLR", "Solaris Power", "Energy", new BigDecimal("128.40"), 0.060),
                new Stock("FINX", "FinEdge Bank", "Finance", new BigDecimal("1105.20"), 0.020),
                new Stock("SAFE", "SafeHarbor Insurance", "Finance", new BigDecimal("640.00"), 0.015),
                new Stock("MEDI", "MediCore Pharma", "Healthcare", new BigDecimal("2210.00"), 0.030),
                new Stock("FRSH", "FreshCart Retail", "Consumer", new BigDecimal("455.60"), 0.025),
                new Stock("AUTO", "Apex Motors", "Automobile", new BigDecimal("980.00"), 0.035),
                new Stock("TELE", "TeleLink Networks", "Telecom", new BigDecimal("212.30"), 0.020)
        );
    }
}
