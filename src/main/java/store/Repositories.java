package store;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;

interface Accounts extends JpaRepository<Account,Long>{
    Optional<Account> findByUsername(String username);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findOneById(Long id);
}
interface Books extends JpaRepository<Book,Long>{
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Book> findOneById(Long id);
    @Query("""
        select b from Book b where
        (locate(lower(:term),lower(b.title))>0 or locate(lower(:term),lower(b.author))>0 or :term='')
        and (:genre='' or lower(b.genre)=lower(:genre))
        and b.price<=:budget and (:available=false or b.stock>0)
        order by b.id
        """)
    List<Book> search(String term,String genre,int budget,boolean available);
}
interface Cart extends JpaRepository<CartLine,Long>{
    List<CartLine> findByBuyerOrderByBookIdAsc(Long buyer);
    Optional<CartLine> findByBuyerAndBookId(Long buyer,Long bookId);
}
interface Purchases extends JpaRepository<Purchase,Long>{
    List<Purchase> findByBuyerOrderByIdDesc(Long buyer);
}
