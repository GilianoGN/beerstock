package one.digitalinnovation.beerstock.service;

import one.digitalinnovation.beerstock.builder.BeerDTOBuilder;
import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.exception.BeerAlreadyRegisteredException;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockEmptyException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.mapper.BeerMapper;
import one.digitalinnovation.beerstock.repository.BeerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Nested;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BeerServiceTest {

    private static final long INVALID_BEER_ID = 1L;

    @Mock
    private BeerRepository beerRepository;

    @InjectMocks
    private BeerService beerService;
  
    private BeerMapper beerMapper = BeerMapper.INSTANCE;
    private BeerDTO defaulBeerDTO; 

    @BeforeEach
    void setUp() {
        //Inicializa um DTO padrão para ser usado em vários testes
        defaulBeerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
    }

    @Nested
    @DisplayName("Cenários Post")
    class PostTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando a cerveja é informada, então ela deve ser criada.")
        void whenBeerInformedThenItShouldBeCreated() throws BeerAlreadyRegisteredException {
            // given
            Beer expectedSavedBeer = beerMapper.toModel(defaulBeerDTO);

            // when
            when(beerRepository.findByName(defaulBeerDTO.getName())).thenReturn(Optional.empty());
            when(beerRepository.save(expectedSavedBeer)).thenReturn(expectedSavedBeer);

            //then
            BeerDTO createdBeerDTO = beerService.createBeer(defaulBeerDTO);

            assertThat(createdBeerDTO.getId(), is(equalTo(defaulBeerDTO.getId())));
            assertThat(createdBeerDTO.getName(), is(equalTo(defaulBeerDTO.getName())));
            assertThat(createdBeerDTO.getQuantity(), is(equalTo(defaulBeerDTO.getQuantity())));
        }

        @Test
        @DisplayName("Quando uma cerveja já registrada for informada, uma exceção deverá ser lançada.")
        void whenAlreadyRegisteredBeerInformedThenAnExceptionShouldBeThrown() {
            // given
            Beer duplicatedBeer = beerMapper.toModel(defaulBeerDTO);

            // when
            when(beerRepository.findByName(defaulBeerDTO.getName())).thenReturn(Optional.of(duplicatedBeer));

            // then
            assertThrows(BeerAlreadyRegisteredException.class, () -> beerService.createBeer(defaulBeerDTO));
        }
    }
    
    @Nested
    @DisplayName("Cenários Get Find By Name")
    class GetFindByNameTests {

        @Test
        @DisplayName("Quando um nome de cerveja válido for fornecido, retorne uma cerveja.")
        void whenValidBeerNameIsGivenThenReturnABeer() throws BeerNotFoundException {
            // given
            Beer expectedFoundBeer = beerMapper.toModel(defaulBeerDTO);

            // when
            when(beerRepository.findByName(expectedFoundBeer.getName())).thenReturn(Optional.of(expectedFoundBeer));

            // then
            BeerDTO foundBeerDTO = beerService.findByName(defaulBeerDTO.getName());

            assertThat(foundBeerDTO, is(equalTo(defaulBeerDTO)));
        }

        @Test
        @DisplayName("Quando for fornecido um nome de cerveja não registrado, lance uma exceção.")
        void whenNotRegisteredBeerNameIsGivenThenThrowAnException() {
            // when
            when(beerRepository.findByName(defaulBeerDTO.getName())).thenReturn(Optional.empty());

            // then
            assertThrows(BeerNotFoundException.class, () -> beerService.findByName(defaulBeerDTO.getName()));
        }
    }

    @Nested
    @DisplayName("Cenários Get List All")
    class GetListAllTests {

        @Test
        @DisplayName("Quando a função 'Listar Cervejas' for chamada, retorne uma lista de cervejas.")
        void whenListBeerIsCalledThenReturnAListOfBeers() {
            // given
            Beer expectedFoundBeer = beerMapper.toModel(defaulBeerDTO);

            //when
            when(beerRepository.findAll()).thenReturn(Collections.singletonList(expectedFoundBeer));

            //then
            List<BeerDTO> foundListBeersDTO = beerService.listAll();

            assertThat(foundListBeersDTO, is(not(empty())));
            assertThat(foundListBeersDTO.get(0), is(equalTo(defaulBeerDTO)));
        }

        @SuppressWarnings("unchecked")
        @Test
        @DisplayName("Quando a lista `Beer` for chamada, retorne uma lista vazia de cervejas.")
        void whenListBeerIsCalledThenReturnAnEmptyListOfBeers() {
            //when
            when(beerRepository.findAll()).thenReturn(Collections.EMPTY_LIST);

            //then
            List<BeerDTO> foundListBeersDTO = beerService.listAll();

            assertThat(foundListBeersDTO, is(empty()));
        }
    }

    @Nested
    @DisplayName("Cenários Delete")
    class DeleteTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando a exclusão for solicitada com um ID válido, a cerveja deverá ser excluída.")
        void whenExclusionIsCalledWithValidIdThenABeerShouldBeDeleted() throws BeerNotFoundException{
            // given
            Beer expectedDeletedBeer = beerMapper.toModel(defaulBeerDTO);

            // when
            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedDeletedBeer));
            doNothing().when(beerRepository).deleteById(defaulBeerDTO.getId());

            // then
            beerService.deleteById(defaulBeerDTO.getId());

            verify(beerRepository, times(1)).findById(defaulBeerDTO.getId());
            verify(beerRepository, times(1)).deleteById(defaulBeerDTO.getId());
        }

    }

    @Nested
    @DisplayName("Cenários Patch Increment")
    class PatchIncrementTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o incremento for chamado, então incremente o estoque de cerveja.")
        void whenIncrementIsCalledThenIncrementBeerStock() throws BeerNotFoundException, BeerStockExceededException {
            //given
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            //when
            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));
            when(beerRepository.save(expectedBeer)).thenReturn(expectedBeer);

            int quantityToIncrement = 10;
            int expectedQuantityAfterIncrement = defaulBeerDTO.getQuantity() + quantityToIncrement;

            // then
            BeerDTO incrementedBeerDTO = beerService.increment(defaulBeerDTO.getId(), quantityToIncrement);

            assertThat(expectedQuantityAfterIncrement, equalTo(incrementedBeerDTO.getQuantity()));
            assertThat(expectedQuantityAfterIncrement, lessThan(defaulBeerDTO.getMax()));
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o incremento for maior que o máximo, lance uma exceção.")
        void whenIncrementIsGreatherThanMaxThenThrowException() {
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));

            int quantityToIncrement = 80;
            assertThrows(BeerStockExceededException.class, () -> beerService.increment(defaulBeerDTO.getId(), quantityToIncrement));
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o incremento após a soma for maior que o máximo, lance uma exceção.")
        void whenIncrementAfterSumIsGreatherThanMaxThenThrowException() {
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));

            int quantityToIncrement = 45;
            assertThrows(BeerStockExceededException.class, () -> beerService.increment(defaulBeerDTO.getId(), quantityToIncrement));
        }

        @Test
        @DisplayName("Quando o incremento for chamado com um ID inválido, lance uma exceção.")
        void whenIncrementIsCalledWithInvalidIdThenThrowException() {
            int quantityToIncrement = 10;

            when(beerRepository.findById(INVALID_BEER_ID)).thenReturn(Optional.empty());

            assertThrows(BeerNotFoundException.class, () -> beerService.increment(INVALID_BEER_ID, quantityToIncrement));
        }
    }

    @Nested
    @DisplayName("Cenários Patch Decrement")
    class PatchDecrementTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o Decrement for chamado, então decremente o estoque de cerveja.")
        void whenDecrementIsCalledThenDecrementBeerStock() throws BeerNotFoundException, BeerStockEmptyException {
            //given
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            //when
            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));
            when(beerRepository.save(expectedBeer)).thenReturn(expectedBeer);

            int quantityToDecrement = 5;
            int expectedQuantityAfterDecrement = defaulBeerDTO.getQuantity() - quantityToDecrement;

            //then
            BeerDTO decrementedBeerDTO = beerService.decrement(defaulBeerDTO.getId(), quantityToDecrement);

            assertThat(expectedQuantityAfterDecrement, equalTo(decrementedBeerDTO.getQuantity()));
            assertThat(expectedQuantityAfterDecrement, greaterThan(0));
            verify(beerRepository, times(1)).save(expectedBeer);
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o decremento for menor que zero, lance uma exceção.")
        void whenDecrementIsLowerThanZeroThenThrowException() {
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));

            int quantityToDecrement = 40;
            assertThrows(BeerStockEmptyException.class, () -> beerService.decrement(defaulBeerDTO.getId(), quantityToDecrement));
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("Quando o decremento for chamado para esvaziar o estoque, esvazie o estoque de cerveja.")
        void whenDecrementIsCalledToEmptyStockThenEmptyBeerStock() throws BeerNotFoundException, BeerStockEmptyException {
            Beer expectedBeer = beerMapper.toModel(defaulBeerDTO);

            when(beerRepository.findById(defaulBeerDTO.getId())).thenReturn(Optional.of(expectedBeer));
            when(beerRepository.save(expectedBeer)).thenReturn(expectedBeer);

            int quantityToDecrement = 10;
            int expectedQuantityAfterDecrement = defaulBeerDTO.getQuantity() - quantityToDecrement;
            BeerDTO decrementedBeerDTO = beerService.decrement(defaulBeerDTO.getId(), quantityToDecrement);

            assertThat(expectedQuantityAfterDecrement, equalTo(0));
            assertThat(expectedQuantityAfterDecrement, equalTo(decrementedBeerDTO.getQuantity()));
        }

        @Test
        @DisplayName("Quando o método decrement é chamado com um ID inválido, lance uma exceção.")
        void whenDecrementIsCalledWithInvalidIdThenThrowException() {
            int quantityToDecrement = 10;

            when(beerRepository.findById(INVALID_BEER_ID)).thenReturn(Optional.empty());

            assertThrows(BeerNotFoundException.class, () -> beerService.decrement(INVALID_BEER_ID, quantityToDecrement));
        }
    }
}