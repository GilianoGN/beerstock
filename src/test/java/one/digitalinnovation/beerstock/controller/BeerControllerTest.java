package one.digitalinnovation.beerstock.controller;

import one.digitalinnovation.beerstock.builder.BeerDTOBuilder;
import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.dto.QuantityDTO;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockEmptyException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.service.BeerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Nested;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.json.MappingJackson2JsonView;

import java.util.Collections;

import static one.digitalinnovation.beerstock.utils.JsonConvertionUtils.asJsonString;
import static org.hamcrest.core.Is.is;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BeerControllerTest {

    private static final String BEER_API_URL_PATH = "/api/v1/beers";
    private static final long VALID_BEER_ID = 1L;
    private static final long INVALID_BEER_ID = 2l;
    private static final String BEER_API_SUBPATH_INCREMENT_URL = "/increment";
    @SuppressWarnings("unused")
    private static final String BEER_API_SUBPATH_DECREMENT_URL = "/decrement";

    private MockMvc mockMvc;

    @Mock
    private BeerService beerService;

    @InjectMocks
    private BeerController beerController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(beerController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setViewResolvers((s, locale) -> new MappingJackson2JsonView())
                .build();
    }

    @Nested
    @DisplayName("Cenários Post")
    class PostTests {

        @SuppressWarnings("null")
        @Test
        void whenPOSTIsCalledThenABeerIsCreated() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            // when
            when(beerService.createBeer(beerDTO)).thenReturn(beerDTO);

            // then
            mockMvc.perform(post(BEER_API_URL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(beerDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name", is(beerDTO.getName())))
                    .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
                    .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())));
        }

        @SuppressWarnings("null")
        @Test
        void whenPOSTIsCalledWithoutRequiredFieldThenAnErrorIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
            beerDTO.setBrand(null);

            // then
            mockMvc.perform(post(BEER_API_URL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(beerDTO)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Cenários Get Find By Name")
    class GetFindByNameTests {

        @SuppressWarnings("null")
        @Test
        void whenGETIsCalledWithValidNameThenOkStatusIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            //when
            when(beerService.findByName(beerDTO.getName())).thenReturn(beerDTO);

            // then
            mockMvc.perform(MockMvcRequestBuilders.get(BEER_API_URL_PATH + "/" + beerDTO.getName())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is(beerDTO.getName())))
                    .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
                    .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())));
        }

        @SuppressWarnings("null")
        @Test
        void whenGETIsCalledWithoutRegisteredNameThenNotFoundStatusIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            //when
            when(beerService.findByName(beerDTO.getName())).thenThrow(BeerNotFoundException.class);

            // then
            mockMvc.perform(MockMvcRequestBuilders.get(BEER_API_URL_PATH + "/" + beerDTO.getName())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Cenários Get List All")
    class GetListAllTests {

        @SuppressWarnings("null")
        @Test
        void whenGETListWithBeersIsCalledThenOkStatusIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            //when
            when(beerService.listAll()).thenReturn(Collections.singletonList(beerDTO));

            // then
            mockMvc.perform(MockMvcRequestBuilders.get(BEER_API_URL_PATH)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].name", is(beerDTO.getName())))
                    .andExpect(jsonPath("$[0].brand", is(beerDTO.getBrand())))
                    .andExpect(jsonPath("$[0].type", is(beerDTO.getType().toString())));
        }

        @SuppressWarnings("null")
        @Test
        void whenGETListWithoutBeersIsCalledThenOkStatusIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            //when
            when(beerService.listAll()).thenReturn(Collections.singletonList(beerDTO));

            // then
            mockMvc.perform(MockMvcRequestBuilders.get(BEER_API_URL_PATH)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());
        }        
    }

    @Nested
    @DisplayName("Cenários Delete")
    class DeleteTests {

        @SuppressWarnings("null")
        @Test
        void whenDELETEIsCalledWithValidIdThenNoContentStatusIsReturned() throws Exception {
            // given
            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();

            //when
            doNothing().when(beerService).deleteById(beerDTO.getId());

            // then
            mockMvc.perform(MockMvcRequestBuilders.delete(BEER_API_URL_PATH + "/" + beerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNoContent());
        }

        @SuppressWarnings("null")
        @Test
        void whenDELETEIsCalledWithInvalidIdThenNotFoundStatusIsReturned() throws Exception {
            //when
            doThrow(BeerNotFoundException.class).when(beerService).deleteById(INVALID_BEER_ID);

            // then
            mockMvc.perform(MockMvcRequestBuilders.delete(BEER_API_URL_PATH + "/" + INVALID_BEER_ID)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Cenários Patch Increment")
    class PatchIncrementTests {

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledToIncrementDiscountThenOKstatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(10)
                    .build();

            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
            beerDTO.setQuantity(beerDTO.getQuantity() + quantityDTO.getQuantity());

            when(beerService.increment(VALID_BEER_ID, quantityDTO.getQuantity())).thenReturn(beerDTO);

            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is(beerDTO.getName())))
                    .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
                    .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())))
                    .andExpect(jsonPath("$.quantity", is(beerDTO.getQuantity())));
        }

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledToIncrementGreatherThanMaxThenBadRequestStatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(30)
                    .build();

            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
            beerDTO.setQuantity(beerDTO.getQuantity() + quantityDTO.getQuantity());

            when(beerService.increment(VALID_BEER_ID, quantityDTO.getQuantity())).thenThrow(BeerStockExceededException.class);

            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO))).andExpect(status().isBadRequest());
        }

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledWithInvalidBeerIdToIncrementThenNotFoundStatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(30)
                    .build();

            when(beerService.increment(INVALID_BEER_ID, quantityDTO.getQuantity())).thenThrow(BeerNotFoundException.class);
            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + INVALID_BEER_ID + BEER_API_SUBPATH_INCREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Cenários Patch Decrement")
    class PatchDecrementTests {

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledToDecrementDiscountThenOKstatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(5)
                    .build();

            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
            beerDTO.setQuantity(beerDTO.getQuantity() + quantityDTO.getQuantity());

            when(beerService.decrement(VALID_BEER_ID, quantityDTO.getQuantity())).thenReturn(beerDTO);

            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_DECREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is(beerDTO.getName())))
                    .andExpect(jsonPath("$.brand", is(beerDTO.getBrand())))
                    .andExpect(jsonPath("$.type", is(beerDTO.getType().toString())))
                    .andExpect(jsonPath("$.quantity", is(beerDTO.getQuantity())));
        }

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledToDecrementLowerThanZeroThenBadRequestStatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(60)
                    .build();

            BeerDTO beerDTO = BeerDTOBuilder.builder().build().toBeerDTO();
            beerDTO.setQuantity(beerDTO.getQuantity() + quantityDTO.getQuantity());

            when(beerService.decrement(VALID_BEER_ID, quantityDTO.getQuantity())).thenThrow(BeerStockEmptyException.class);

            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + VALID_BEER_ID + BEER_API_SUBPATH_DECREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO))).andExpect(status().isBadRequest());
        }

        @SuppressWarnings("null")
        @Test
        void whenPATCHIsCalledWithInvalidBeerIdToDecrementThenNotFoundStatusIsReturned() throws Exception {
            QuantityDTO quantityDTO = QuantityDTO.builder()
                    .quantity(5)
                    .build();

            when(beerService.decrement(INVALID_BEER_ID, quantityDTO.getQuantity())).thenThrow(BeerNotFoundException.class);
            mockMvc.perform(MockMvcRequestBuilders.patch(BEER_API_URL_PATH + "/" + INVALID_BEER_ID + BEER_API_SUBPATH_DECREMENT_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(asJsonString(quantityDTO)))
                    .andExpect(status().isNotFound());
        }
    }
}