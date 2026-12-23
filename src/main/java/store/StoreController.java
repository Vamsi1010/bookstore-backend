package store;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
import static store.Dto.*;

@RestController
@RequestMapping("/api")
public class StoreController {
    private final StoreService service;
    StoreController(StoreService service){this.service=service;}

    @GetMapping("/books")
    public List<Item> catalog(@RequestParam(defaultValue="") String term,
            @RequestParam(defaultValue="") String genre,@RequestParam(defaultValue="100000") int budget,
            @RequestParam(defaultValue="false") boolean available){
        return service.search(term,genre,budget,available);
    }
    @PostMapping("/admin/books")
    public Item add(@Valid @RequestBody NewBook data){return service.add(data);}
    @PutMapping("/admin/books/{id}")
    public void edit(@PathVariable long id,@Valid @RequestBody Inventory data){service.revise(id,data);}
    @GetMapping("/cart")
    public Basket cart(){return service.basket();}
    @PutMapping("/cart/{id}")
    public void change(@PathVariable long id,@Valid @RequestBody Quantity data){service.update(id,data.quantity());}
    @PostMapping("/orders")
    public Receipt place(@RequestBody List<Confirmation> quote){return service.checkout(quote);}
    @GetMapping("/orders")
    public List<Receipt> history(){return service.history();}
}
