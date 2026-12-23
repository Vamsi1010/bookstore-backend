package store;
import jakarta.validation.constraints.*;
import java.util.List;

public class Dto {
    public record Item(long id,String title,String author,String genre,int price,int stock,long revision){
        Item(Book b){this(b.id,b.title,b.author,b.genre,b.price,b.stock,b.revision);}
    }
    public record Quantity(@NotNull @Min(0) @Max(99) Integer quantity){}
    public record NewBook(@NotBlank @Size(max=90) String title,@NotBlank @Size(max=65) String author,
        @NotBlank @Size(max=30) String genre,@NotNull @Min(1) @Max(100000) Integer price,
        @NotNull @Min(0) @Max(100000) Integer stock){}
    public record Inventory(@NotNull @Min(1) @Max(100000) Integer price,
        @NotNull @Min(0) @Max(100000) Integer stock,@NotNull Long revision){}
    public record Line(Item book,int quantity){}
    public record Basket(List<Line> lines,long total){}
    public record Confirmation(long id,int quantity,int price){}
    public record Sold(String title,String author,int price,int quantity){}
    public record Receipt(long id,String placed,long total,List<Sold> lines){
        Receipt(Purchase p){this(p.id,p.placed.toString(),p.total,p.lines.stream()
            .map(x->new Sold(x.title,x.author,x.price,x.quantity)).toList());}
    }
}
