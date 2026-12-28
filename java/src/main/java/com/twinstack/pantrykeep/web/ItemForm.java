package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemUnit;

/**
 * Dữ liệu form "Thêm món". Mọi field là String để giữ nguyên chữ người dùng gõ
 * khi phải hiện lại form báo lỗi.
 */
public class ItemForm {
    private String name = "";
    private String category = ItemCategory.THUC_PHAM.name();
    private String location = ItemLocation.TU_LANH.name();
    private String unit = ItemUnit.CAI.name();
    private String quantity = "";
    private String threshold = "";
    private String expiry = "";
    private String note = "";

    Item toItem() {
        return new Item(
                name,
                FormInput.choice(ItemCategory.class, category, "Nhóm"),
                FormInput.choice(ItemLocation.class, location, "Vị trí"),
                FormInput.choice(ItemUnit.class, unit, "Đơn vị"),
                FormInput.decimal(quantity, "Số lượng"),
                FormInput.decimal(threshold, "Ngưỡng đi chợ"),
                FormInput.optionalDate(expiry),
                FormInput.trimToNull(note));
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getThreshold() {
        return threshold;
    }

    public void setThreshold(String threshold) {
        this.threshold = threshold;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
