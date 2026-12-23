package store;

import static store.Dto.*;
import static org.springframework.http.HttpStatus.*;
import java.util.*;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class StoreService {
    private final Accounts accounts;
    private final Books books;
    private final Cart cart;
    private final Purchases purchases;
    private final Auth auth;

    StoreService(Accounts accounts,Books books,Cart cart,Purchases purchases,Auth auth){
        this.accounts=accounts;
        this.books=books;
        this.cart=cart;
        this.purchases=purchases;
        this.auth=auth;
    }

    private Account customer(boolean lock){
        Account a=auth.account();
        if(a.admin)throw new ResponseStatusException(FORBIDDEN);
        return lock?accounts.findOneById(a.id).orElseThrow():a;
    }

    private void admin(){
        if(!auth.account().admin)throw new ResponseStatusException(FORBIDDEN);
    }

    private Book locked(long id){
        return books.findOneById(id).orElseThrow(()->new ResponseStatusException(NOT_FOUND));
    }

    @Transactional(readOnly=true)
    public List<Item> search(String term,String genre,int budget,boolean available){
        return books.search(term.strip(),genre.strip(),budget,available).stream().map(Item::new).toList();
    }

    public Item add(NewBook b){
        admin();
        return new Item(books.save(new Book(b.title().strip(),b.author().strip(),b.genre().strip(),b.price(),b.stock())));
    }

    public void revise(long id,Inventory patch){
        admin();
        Book b=locked(id);
        if(!b.revision.equals(patch.revision()))throw new ResponseStatusException(CONFLICT);
        b.price=patch.price();
        b.stock=patch.stock();
    }

    @Transactional(readOnly=true)
    public Basket basket(){
        long buyer=customer(false).id;
        List<Line> lines=new ArrayList<>();
        long total=0;
        for(CartLine line:cart.findByBuyerOrderByBookIdAsc(buyer)){
            Book b=books.findById(line.bookId).orElseThrow();
            lines.add(new Line(new Item(b),line.quantity));
            total+=(long)b.price*line.quantity;
        }
        return new Basket(lines,total);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public void update(long id,int count){
        long buyer=customer(true).id;
        CartLine line=cart.findByBuyerAndBookId(buyer,id).orElse(null);
        if(count==0){
            if(line!=null)cart.delete(line);
            return;
        }
        Book b=locked(id);
        if(count>b.stock)throw new ResponseStatusException(CONFLICT);
        if(line==null)line=new CartLine();
        line.bookId=id;
        line.buyer=buyer;
        line.quantity=count;
        cart.save(line);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Receipt checkout(List<Confirmation> expected){
        long buyer=customer(true).id;
        // Lock titles in the same order for every checkout. Recheck stock and quoted prices.
        var lines=cart.findByBuyerOrderByBookIdAsc(buyer);
        if(lines.isEmpty()||lines.size()!=expected.size())throw new ResponseStatusException(CONFLICT);
        Purchase order=new Purchase();
        order.placed=Instant.now();
        order.buyer=buyer;
        for(int i=0;i<lines.size();i++){
            CartLine l=lines.get(i);
            Book book=locked(l.bookId);
            Confirmation quote=expected.get(i);
            if(l.quantity>book.stock || !new Confirmation(book.id,l.quantity,book.price).equals(quote))
                throw new ResponseStatusException(CONFLICT);
            book.stock-=l.quantity;
            order.total+=(long)book.price*l.quantity;
            order.lines.add(new ReceiptLine(book,l.quantity));
        }
        purchases.save(order);
        cart.deleteAll(lines);
        return new Receipt(order);
    }

    @Transactional(readOnly=true)
    public List<Receipt> history(){
        return purchases.findByBuyerOrderByIdDesc(customer(false).id).stream().map(Receipt::new).toList();
    }
}
