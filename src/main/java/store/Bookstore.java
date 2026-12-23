package store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;

@SpringBootApplication
public class Bookstore {
    public static void main(String[] args) {
        SpringApplication.run(Bookstore.class,args);
    }

    @Bean
    CommandLineRunner seed(Accounts accounts,Books books){
        return args->{
            if(accounts.findByUsername("admin").isEmpty()){
                String pass=System.getenv("ADMIN_PASSWORD");
                if(pass==null||pass.isBlank()||pass.length()<10||pass.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
                    throw new IllegalStateException("Set ADMIN_PASSWORD for first launch (10 to 72 ASCII characters).");
                Account a=new Account();
                a.username="admin";
                a.admin=true;
                a.passwordHash=new BCryptPasswordEncoder(11).encode(pass);
                accounts.save(a);
            }
            if(books.count()==0) books.saveAll(List.of(
                new Book("The Last Monsoon","Anika Rao","Fiction",349,12),
                new Book("Orbit of Light","Kiran Shah","Sci-fi",459,9),
                new Book("A Quiet Garden","Mira Das","Poetry",249,8),
                new Book("The Indigo Key","Ravi Sen","Mystery",399,3),
                new Book("Small Beginnings","Isha Menon","Nonfiction",299,10),
                new Book("A Map of Salt","Dev Anand","Fiction",499,6),
                new Book("Signals at Dawn","Nila Roy","Sci-fi",379,4),
                new Book("Code by Example","Arun Iyer","Technology",599,15),
                new Book("The Sixth Room","Sara John","Mystery",329,0),
                new Book("Letters to June","Tara Joseph","Poetry",199,5),
                new Book("Practical SQL","Anil Verma","Technology",549,11),
                new Book("Along the Coast","Neha Gupta","Nonfiction",429,8)
            ));
        };
    }
}
