package quickcommerce.models;

public class DeliveryPartner {
    private String id;
    private String name;
    private Status status;
    private Rating rating;


    public DeliveryPartner(String id, String name) {
        this.id = id;
        this.name = name;
        this.status = Status.AVAILABLE;
        this.rating = new Rating();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Rating getRating() {
        return rating;
    }

    public void setRating(Rating rating) {
        this.rating = rating;
    }
}
