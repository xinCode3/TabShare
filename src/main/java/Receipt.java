import java.time.LocalDate;

public record Receipt(User owner, String store, double cost, LocalDate date) {
    @Override
    public String toString() {
        return "Owner: " + owner + " Store: " + store + " Date: " + date + " Cost: " + cost;
    }
}