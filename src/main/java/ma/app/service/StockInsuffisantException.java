package ma.app.service;

public class StockInsuffisantException extends RegleMetierException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}