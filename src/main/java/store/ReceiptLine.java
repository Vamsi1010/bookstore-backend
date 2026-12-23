package store;
import jakarta.persistence.*;

@Embeddable
public class ReceiptLine {
    String title;
    String author;
    int quantity;
    int price;
    protected ReceiptLine(){}
    ReceiptLine(Book book,int quantity){
        title=book.title;
        author=book.author;
        price=book.price;
        this.quantity=quantity;
    }
}
