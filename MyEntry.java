public class MyEntry {

    int id;
    String title;
    String status;
    int rating;
    String review;

    MyEntry(int id, String title, String status) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.rating = 0;
        this.review = "";
    }

    String display() {
        String s = id + ". " + title + " [" + status + "]";
        if (rating > 0) s += " Rating: " + rating;
        if (!review.equals("")) s += " | " + review;
        return s;
    }
}
