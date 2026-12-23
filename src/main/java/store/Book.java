package store;

import jakarta.persistence.*;

@Entity
public class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    String title;
    String author;
    String genre;
    int price;
    int stock;
    @Version Long revision;

    protected Book(){}
    Book(String title,String author,String genre,int price,int stock){
        this.title=title;
        this.author=author;
        this.genre=genre;
        this.price=price;
        this.stock=stock;
    }
}
