package store;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"buyer","book_id"}))
public class CartLine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long buyer;
    @Column(name="book_id",nullable=false) Long bookId;
    int quantity;
}
