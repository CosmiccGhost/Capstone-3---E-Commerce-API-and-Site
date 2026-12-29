
package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShoppingCartService
{
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository,
                               ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // Retrieve the user's cart
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart shoppingCart = new ShoppingCart();

        for (CartItem cartItem : shoppingCartRepository.findByUserId(userId))
        {
            Product product = productService.getById(cartItem.getProductId());

            if (product != null)
            {
                ShoppingCartItem item = new ShoppingCartItem();
                item.setProduct(product);
                item.setQuantity(cartItem.getQuantity());

                shoppingCart.add(item);
            }
        }

        return shoppingCart;
    }

    // Add a product to the cart
    public ShoppingCart addProduct(int userId, int productId)
    {
        Product product = productService.getById(productId);

        if (product == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        CartItem existingItem =
                shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existingItem != null)
        {
            existingItem.setQuantity(existingItem.getQuantity() + 1);
            shoppingCartRepository.save(existingItem);
        }
        else
        {
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setProductId(productId);
            newItem.setQuantity(1);

            shoppingCartRepository.save(newItem);
        }

        return getByUserId(userId);
    }

    // Update the quantity of a product
    public ShoppingCart updateProduct(int userId, int productId, ShoppingCartItem item)
    {
        if (item.getQuantity() < 1)
        {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be at least 1");
        }

        CartItem existingItem =
                shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existingItem == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }

        existingItem.setQuantity(item.getQuantity());
        shoppingCartRepository.save(existingItem);

        return getByUserId(userId);
    }

    // Remove one product from the user's cart
    @Transactional
    public ShoppingCart removeProduct(int userId, int productId)
    {
        shoppingCartRepository.deleteByUserIdAndProductId(userId, productId);

        return getByUserId(userId);
    }

    // Clear the user's cart
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);

        return getByUserId(userId);
    }
}
