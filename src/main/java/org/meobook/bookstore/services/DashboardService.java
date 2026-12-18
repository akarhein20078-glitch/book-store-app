package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Order;
import org.meobook.bookstore.repos.BookRepo;
import org.meobook.bookstore.repos.OrderRepo;
import org.meobook.bookstore.repos.UserRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class DashboardService {

    private final BookRepo bookRepo;
    private final UserRepo userRepo;
    private final OrderRepo orderRepo;

    public long totalBooks() { return bookRepo.count(); }
    public long totalCustomers() { return userRepo.countByRoleName("ROLE_CUSTOMER"); }
    public long totalManagers() { return userRepo.countByRoleName("ROLE_MANAGER"); }
    public long totalOrders() { return orderRepo.count(); }
    public Double totalSales() { Double total = orderRepo.sumTotalSales(); return total != null ? total : 0.0; }
    public List<Order> recentOrders() { return orderRepo.findTop5ByOrderByCreatedAtDesc(); }

    public List<Map<String, Object>> bestSellingBooks() {
        List<Object[]> rows = orderRepo.findBestSellingBooks();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> m = new HashMap<>();
            m.put("title", row[0]);
            m.put("totalSold", row[1]);
            m.put("revenue", row[2]);
            result.add(m);
        }
        return result;
    }

    public Map<String, Object> inventoryInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("inStock", bookRepo.countInStock());
        info.put("outOfStock", bookRepo.countOutOfStock());
        info.put("totalUnits", bookRepo.sumStock());
        return info;
    }
}
