package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.ActorContext;
import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.ExpiryStatus;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.LookupKind;
import com.twinstack.pantrykeep.domain.LookupValue;
import com.twinstack.pantrykeep.domain.MovementType;
import com.twinstack.pantrykeep.domain.ShopInvestedLine;
import com.twinstack.pantrykeep.domain.ShopMonthLine;
import com.twinstack.pantrykeep.domain.ShopOverview;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import com.twinstack.pantrykeep.domain.WasteLine;
import com.twinstack.pantrykeep.i18n.Messages;
import com.twinstack.pantrykeep.web.FormInput;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class PantryApiController {
    private final ItemStore store;
    private final Clock clock;

    public PantryApiController(ItemStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        LocalDate today = today();
        List<Item> soon = store.soon(today);
        List<Item> expired = store.expired(today);
        long toBuy = store.shoppingList().stream()
                .filter(line -> line.getStatus() == ShoppingStatus.OPEN)
                .count();
        List<ItemResponse> alerts = new ArrayList<>();
        expired.forEach(item -> alerts.add(ItemResponse.from(item, today)));
        soon.forEach(item -> alerts.add(ItemResponse.from(item, today)));
        return new DashboardResponse(today, soon.size(), expired.size(), toBuy, alerts);
    }

    @GetMapping("/items")
    public PageResponse<ItemResponse> listItems(
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "expiry", required = false) String expiry,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        String wantedLocation = blankToNull(location);
        if (wantedLocation != null) {
            store.requireLookup(LookupKind.LOCATION, wantedLocation);
        }
        ExpiryStatus wantedStatus = parseEnum(ExpiryStatus.class, expiry, Messages.get("field.expiryStatus"));
        LocalDate today = today();

        List<ItemResponse> filtered = store.allNewestFirst().stream()
                .filter(item -> wantedLocation == null || wantedLocation.equals(item.getLocation()))
                .filter(item -> wantedStatus == null || ExpiryCalculator.status(item, today) == wantedStatus)
                .filter(item -> NameLike.matches(item.getName(), name))
                .map(item -> ItemResponse.from(item, today))
                .toList();
        return ListPages.slice(filtered, page, size);
    }

    @GetMapping("/items/{id}")
    public ItemResponse getItem(@PathVariable("id") String id) {
        return ItemResponse.from(store.requireItem(id), today());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(@RequestBody ItemWriteRequest body) {
        Item item = newItem(body, body.quantity());
        store.add(item);
        return ItemResponse.from(store.requireItem(item.getId()), today());
    }

    @PutMapping("/items/{id}")
    public ItemResponse updateItem(@PathVariable("id") String id, @RequestBody ItemWriteRequest body) {
        Item changes = newItem(body, store.requireItem(id).getQuantity());
        return ItemResponse.from(store.update(id, changes), today());
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable("id") String id) {
        store.delete(id);
    }

    @PostMapping("/items/{id}/stock")
    public ItemResponse adjustStock(
            @PathVariable("id") String id,
            @RequestBody StockAdjustRequest body) {
        Item current = store.requireItem(id);
        MovementType type = requireEnum(MovementType.class, body.type(), Messages.get("field.movementType"));
        String reason = body.reason() == null || body.reason().isBlank() ? null : body.reason().trim();
        Item updated = switch (type) {
            case CONSUME -> store.consume(id, body.amount(), reason);
            case IN -> store.receive(id, body.amount(), reason, body.expiryDate(), today());
            case ADJUST -> store.adjustTo(id, body.countedQuantity(), reason);
            case SELL -> throw new IllegalArgumentException(Messages.get("error.input.invalid", Messages.get("field.movementType")));
            case DISCARD -> {
                if (current.getCatalog() == Catalog.SHOP) {
                    if (!Boolean.TRUE.equals(body.confirm())) {
                        throw new IllegalArgumentException(Messages.get("error.stock.waste.confirm"));
                    }
                    yield store.waste(id, body.amount(), reason);
                }
                if (!Boolean.TRUE.equals(body.confirm())) {
                    throw new IllegalArgumentException(Messages.get("error.stock.discard.confirm"));
                }
                yield store.discardExpired(id, today(), reason);
            }
        };
        return ItemResponse.from(updated, today());
    }

    @PostMapping("/items/{id}/sell")
    public ItemResponse sell(@PathVariable("id") String id, @RequestBody SellRequest body) {
        return ItemResponse.from(store.sell(id, body.amount()), today());
    }

    @GetMapping("/expiry")
    public ExpiryResponse expiry(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "soonPage", defaultValue = "1") int soonPage,
            @RequestParam(name = "expiredPage", defaultValue = "1") int expiredPage,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        LocalDate today = today();
        List<ItemResponse> soon = store.soon(today).stream()
                .filter(item -> NameLike.matches(item.getName(), name))
                .map(item -> ItemResponse.from(item, today))
                .toList();
        List<ItemResponse> expired = store.expired(today).stream()
                .filter(item -> NameLike.matches(item.getName(), name))
                .map(item -> ItemResponse.from(item, today))
                .toList();
        return new ExpiryResponse(ListPages.slice(soon, soonPage, size), ListPages.slice(expired, expiredPage, size));
    }

    @PostMapping("/shopping")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingLineResponse addShopping(@RequestBody ManualShoppingRequest body) {
        String category = body.category() == null || body.category().isBlank()
                ? defaultCode(LookupKind.CATEGORY, "KHAC")
                : store.requireLookup(LookupKind.CATEGORY, body.category()).code();
        String location = body.location() == null || body.location().isBlank()
                ? defaultCode(LookupKind.LOCATION, "KHO")
                : store.requireLookup(LookupKind.LOCATION, body.location()).code();
        var line = store.addManualShopping(
                body.name(),
                category,
                location,
                store.requireLookup(LookupKind.UNIT, body.unit()).code(),
                body.suggestedQty());
        Item item = store.requireItem(line.getItemId());
        return toShopping(line, item);
    }

    @GetMapping("/shopping")
    public ShoppingListResponse shopping(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "openPage", defaultValue = "1") int openPage,
            @RequestParam(name = "purchasedPage", defaultValue = "1") int purchasedPage,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        List<ShoppingLineResponse> lines = shoppingLines().stream()
                .filter(line -> NameLike.matches(line.itemName(), name))
                .toList();
        List<ShoppingLineResponse> open = lines.stream()
                .filter(line -> ShoppingStatus.OPEN.name().equals(line.status()))
                .toList();
        List<ShoppingLineResponse> purchased = lines.stream()
                .filter(line -> ShoppingStatus.PURCHASED.name().equals(line.status()))
                .toList();
        return new ShoppingListResponse(
                ListPages.slice(open, openPage, size),
                ListPages.slice(purchased, purchasedPage, size));
    }

    private List<ShoppingLineResponse> shoppingLines() {
        Map<String, Item> items = store.allNewestFirst().stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        return store.shoppingList().stream()
                .filter(line -> items.containsKey(line.getItemId()))
                .map(line -> toShopping(line, items.get(line.getItemId())))
                .toList();
    }

    @PostMapping("/shopping/{id}/purchased")
    public ShoppingLineResponse markPurchased(
            @PathVariable("id") String id,
            @RequestBody PurchasedRequest body) {
        store.markPurchased(id, body.purchased());
        return shoppingLines().stream()
                .filter(line -> line.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.shopping.notFound")));
    }

    @PostMapping("/shopping/{id}/receive")
    public ItemResponse receive(
            @PathVariable("id") String id,
            @RequestBody ReceiveRequest body) {
        Item updated = store.receivePurchased(id, body.receivedQty(), body.expiryDate(), today());
        return ItemResponse.from(updated, today());
    }

    @GetMapping("/reports/waste")
    public WasteReportResponse waste(
            @RequestParam(name = "month", required = false) String month,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        YearMonth selected = FormInput.monthOrNull(month);
        boolean invalid = month != null && !month.isBlank() && selected == null;
        if (selected == null) {
            selected = YearMonth.now(clock);
        }
        List<WasteLine> lines = store.wasteReport(selected).stream()
                .filter(line -> NameLike.matches(line.getItemName(), name))
                .toList();
        int total = lines.stream().mapToInt(WasteLine::getDiscardCount).sum();
        List<WasteLineResponse> body = lines.stream()
                .map(line -> new WasteLineResponse(
                        line.getItemName(),
                        line.getUnit(),
                        line.getDiscardCount(),
                        line.getDiscardedQty()))
                .toList();
        PageResponse<WasteLineResponse> sliced = ListPages.slice(body, page, size);
        return new WasteReportResponse(
                selected.format(FormInput.MONTH_UI),
                invalid,
                total,
                sliced.data(),
                sliced.pagination());
    }

    @GetMapping("/reports/shop-month")
    public ShopMonthReportResponse shopMonth(
            @RequestParam(name = "month", required = false) String month,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        if (ActorContext.catalog() != Catalog.SHOP) {
            throw new IllegalArgumentException(Messages.get("error.auth.forbidden"));
        }
        YearMonth selected = FormInput.monthOrNull(month);
        boolean invalid = month != null && !month.isBlank() && selected == null;
        if (selected == null) {
            selected = YearMonth.now(clock);
        }
        List<ShopMonthLine> lines = store.shopMonthReport(selected).stream()
                .filter(line -> NameLike.matches(line.itemName(), name))
                .toList();
        long revenue = lines.stream().mapToLong(ShopMonthLine::revenue).sum();
        long cogs = lines.stream().mapToLong(ShopMonthLine::cogs).sum();
        long invested = store.shopMonthInvestedLines(selected).stream()
                .filter(line -> NameLike.matches(line.itemName(), name))
                .mapToLong(ShopInvestedLine::invested)
                .sum();
        java.math.BigDecimal wasted = lines.stream()
                .map(ShopMonthLine::wastedQty)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        List<ShopMonthLineResponse> body = lines.stream()
                .map(line -> new ShopMonthLineResponse(
                        line.itemName(),
                        line.unit(),
                        line.deleted(),
                        line.closingQty(),
                        line.soldQty(),
                        line.consumedQty(),
                        line.wastedQty(),
                        line.revenue(),
                        line.cogs()))
                .toList();
        PageResponse<ShopMonthLineResponse> sliced = ListPages.slice(body, page, size);
        return new ShopMonthReportResponse(
                selected.format(FormInput.MONTH_UI),
                invalid,
                sliced.data(),
                new ShopMonthTotalsResponse(revenue, cogs, wasted, invested),
                sliced.pagination());
    }

    @GetMapping("/reports/shop-overview")
    public ShopOverview shopOverview() {
        if (ActorContext.catalog() != Catalog.SHOP) {
            throw new IllegalArgumentException(Messages.get("error.auth.forbidden"));
        }
        return store.shopOverview();
    }

    private ShoppingLineResponse toShopping(ShoppingItem line, Item item) {
        return new ShoppingLineResponse(
                line.getId(),
                line.getItemId(),
                item.getName(),
                item.getUnit(),
                line.getSuggestedQty(),
                item.getQuantity(),
                item.getReorderThreshold(),
                line.getStatus().name(),
                line.getPurchasedAt(),
                item.getExpiryDate(),
                ExpiryCalculator.status(item, today()).name());
    }

    private Item newItem(ItemWriteRequest body, java.math.BigDecimal quantity) {
        String category = store.requireLookup(LookupKind.CATEGORY, body.category()).code();
        String location = store.requireLookup(LookupKind.LOCATION, body.location()).code();
        String unit = store.requireLookup(LookupKind.UNIT, body.unit()).code();
        if (ActorContext.catalog() == Catalog.SHOP) {
            return Item.shop(
                    body.name(),
                    category,
                    location,
                    unit,
                    quantity,
                    body.reorderThreshold(),
                    body.expiryDate(),
                    body.note(),
                    body.costPrice(),
                    body.sellPrice());
        }
        return new Item(
                body.name(),
                category,
                location,
                unit,
                quantity,
                body.reorderThreshold(),
                body.expiryDate(),
                body.note());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private String defaultCode(LookupKind kind, String preferred) {
        List<LookupValue> values = store.lookups(kind);
        return values.stream()
                .filter(value -> preferred.equals(value.code()))
                .map(LookupValue::code)
                .findFirst()
                .orElseGet(() -> values.isEmpty() ? preferred : values.get(0).code());
    }

    private static String blankToNull(String raw) {
        return raw == null || raw.isBlank() ? null : raw.trim();
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return requireEnum(type, raw, field);
    }

    private static <E extends Enum<E>> E requireEnum(Class<E> type, String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", field));
        }
        try {
            return Enum.valueOf(type, raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", field));
        }
    }

    public record DashboardResponse(
            LocalDate today,
            int soonCount,
            int expiredCount,
            long toBuyCount,
            List<ItemResponse> alerts) {
    }

    public record ExpiryResponse(PageResponse<ItemResponse> soon, PageResponse<ItemResponse> expired) {
    }

    public record ShoppingListResponse(
            PageResponse<ShoppingLineResponse> open,
            PageResponse<ShoppingLineResponse> purchased) {
    }

    public record WasteLineResponse(String itemName, String unit, int discardCount, java.math.BigDecimal discardedQty) {
    }

    public record WasteReportResponse(
            String month,
            boolean monthInvalid,
            int total,
            List<WasteLineResponse> lines,
            PageResponse.Pagination pagination) {
    }

    public record ShopMonthLineResponse(
            String itemName,
            String unit,
            boolean deleted,
            java.math.BigDecimal closingQty,
            java.math.BigDecimal soldQty,
            java.math.BigDecimal consumedQty,
            java.math.BigDecimal wastedQty,
            long revenue,
            long cogs) {
    }

    public record ShopMonthTotalsResponse(long revenue, long cogs, java.math.BigDecimal wasted, long invested) {
    }

    public record ShopMonthReportResponse(
            String month,
            boolean monthInvalid,
            List<ShopMonthLineResponse> lines,
            ShopMonthTotalsResponse totals,
            PageResponse.Pagination pagination) {
    }

    public record ManualShoppingRequest(
            String name,
            String unit,
            java.math.BigDecimal suggestedQty,
            String category,
            String location) {
    }
}
