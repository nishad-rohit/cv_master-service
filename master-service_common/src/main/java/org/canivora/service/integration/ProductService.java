package org.canivora.service.integration;

import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductFilterDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;

import java.util.List;

import javax.validation.Valid;

public interface ProductService {
     ProductDto findProductById(@Valid String productId, String locale);
   ProductOrderedInventoryDto findOrderedProductQuantity(String productId);
   List<ProductDto> getFilteredProduct(ProductFilterDto product);

}
