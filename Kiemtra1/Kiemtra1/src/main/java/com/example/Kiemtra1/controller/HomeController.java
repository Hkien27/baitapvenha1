package com.example.Kiemtra1.controller;

import com.example.Kiemtra1.dto.CartItem;
import com.example.Kiemtra1.model.Order;
import com.example.Kiemtra1.model.Product;
import com.example.Kiemtra1.repository.CategoryRepository;
import com.example.Kiemtra1.service.CartService;
import com.example.Kiemtra1.service.OrderService;
import com.example.Kiemtra1.service.ProductImageService;
import com.example.Kiemtra1.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class HomeController {

    private static final int PAGE_SIZE = 5;

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final CartService cartService;
    private final OrderService orderService;
    private final ProductImageService productImageService;

    public HomeController(ProductService productService,
                          CategoryRepository categoryRepository,
                          CartService cartService,
                          OrderService orderService,
                          ProductImageService productImageService) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
        this.cartService = cartService;
        this.orderService = orderService;
        this.productImageService = productImageService;
    }

    @GetMapping({"/", "/home"})
    public String home(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "default") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       HttpSession session,
                       Model model) {
        int currentPage = Math.max(page, 0);
        Page<Product> products = productService.findProducts(keyword, categoryId, sort, currentPage, PAGE_SIZE);

        if (currentPage >= products.getTotalPages() && products.getTotalPages() > 0) {
            currentPage = products.getTotalPages() - 1;
            products = productService.findProducts(keyword, categoryId, sort, currentPage, PAGE_SIZE);
        }

        List<CartItem> cart = cartService.getCart(session);
        model.addAttribute("products", products.getContent());
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", Math.max(products.getTotalPages(), 1));
        model.addAttribute("hasNext", products.hasNext());
        model.addAttribute("hasPrevious", products.hasPrevious());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("cartItems", cart);
        model.addAttribute("cartCount", cartService.getCartCount(session));
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        return "home";
    }

    @PostMapping("/cart/add")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Product product = productService.getById(productId);
        String image = productImageService.resolveImage(product.getName(), product.getImage());
        cartService.addToCart(session, product, image, quantity);
        redirectAttributes.addFlashAttribute("message", "Da them san pham vao gio hang.");
        return "redirect:/home";
    }

    @GetMapping("/cart")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String cart(HttpSession session, Model model) {
        List<CartItem> cartItems = cartService.getCart(session);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartCount", cartService.getCartCount(session));
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        return "cart";
    }

    @PostMapping("/cart/remove")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String removeFromCart(@RequestParam Long productId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(session, productId);
        redirectAttributes.addFlashAttribute("cartMessage", "Da xoa san pham khoi gio hang.");
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String checkout(@RequestParam String customerName,
                           @RequestParam String phoneNumber,
                           @RequestParam String address,
                           @RequestParam(required = false, defaultValue = "") String note,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        List<CartItem> cartItems = cartService.getCart(session);
        if (cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("cartMessage", "Gio hang dang rong.");
            return "redirect:/cart";
        }

        if (customerName.isBlank() || phoneNumber.isBlank() || address.isBlank()) {
            redirectAttributes.addFlashAttribute("cartMessage", "Vui long nhap day du thong tin dat hang.");
            return "redirect:/cart";
        }

        Order order = orderService.checkout(cartItems, customerName.trim(), phoneNumber.trim(), address.trim(), note.trim());
        cartService.clearCart(session);
        redirectAttributes.addFlashAttribute("cartMessage", "Dat hang thanh cong. Ma don hang: " + order.getId());
        redirectAttributes.addFlashAttribute("lastOrderId", order.getId());
        redirectAttributes.addFlashAttribute("lastOrderTotal", order.getTotalAmount());
        redirectAttributes.addFlashAttribute("lastOrderCustomer", order.getCustomerName());
        redirectAttributes.addFlashAttribute("lastOrderPhone", order.getPhoneNumber());
        redirectAttributes.addFlashAttribute("lastOrderAddress", order.getAddress());
        return "redirect:/cart";
    }
}
