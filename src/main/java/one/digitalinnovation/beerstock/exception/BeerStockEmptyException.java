package one.digitalinnovation.beerstock.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BeerStockEmptyException extends Exception {

    public BeerStockEmptyException(Long id, int quantityToDecrement, int stockQuantity) {
        super(String.format("Beer with ID %s does not have enough stock to decrement %s units. Exist is %s units.", id, quantityToDecrement, stockQuantity));
    }
}