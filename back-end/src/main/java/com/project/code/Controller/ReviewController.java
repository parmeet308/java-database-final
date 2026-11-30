package com.project.code.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.Customer;
import com.project.code.Model.Review;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.ReviewRepository;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping("/{storeId}/{productId}")
    public Map<String, Object> getReviews(@PathVariable Long storeId, @PathVariable Long productId) {
        List<Review> reviews = reviewRepository.findByStoreIdAndProductId(storeId, productId);

        List<Map<String, Object>> reviewsWithCustomerNames = new ArrayList<>();
        for (Review review : reviews) {
            Map<String, Object> reviewMap = new HashMap<>();
            // key is "review" because reviews.html reads review.review for the text
            reviewMap.put("review", review.getComment());
            reviewMap.put("rating", review.getRating());

            Customer customer = customerRepository.findByid(review.getCustomerId());
            reviewMap.put("customerName", customer != null ? customer.getName() : "Unknown");

            reviewsWithCustomerNames.add(reviewMap);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("reviews", reviewsWithCustomerNames);
        return map;
    }

    @GetMapping
    public Map<String, Object> getAllReviews() {
        Map<String, Object> map = new HashMap<>();
        map.put("reviews", reviewRepository.findAll());
        return map;
    }
}
