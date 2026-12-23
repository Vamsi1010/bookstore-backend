package store;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
public class Purchase {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    Long buyer;
    Instant placed;
    long total;
    @ElementCollection @OrderColumn(name="position_no")
    List<ReceiptLine> lines=new ArrayList<>();
}
