package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.LookupKind;
import com.twinstack.pantrykeep.domain.LookupValue;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lookups")
public class LookupController {
    private final ItemStore store;

    public LookupController(ItemStore store) {
        this.store = store;
    }

    @GetMapping
    public LookupsResponse list() {
        return new LookupsResponse(
                toRows(store.lookups(LookupKind.CATEGORY)),
                toRows(store.lookups(LookupKind.LOCATION)),
                toRows(store.lookups(LookupKind.UNIT)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LookupRow create(@RequestBody LookupWriteRequest body) {
        return LookupRow.from(store.addLookup(LookupKind.parse(body.kind()), body.label()));
    }

    @PutMapping("/{id}")
    public LookupRow rename(@PathVariable("id") String id, @RequestBody LookupRenameRequest body) {
        return LookupRow.from(store.renameLookup(id, body.label()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") String id) {
        store.deleteLookup(id);
    }

    private static List<LookupRow> toRows(List<LookupValue> values) {
        return values.stream().map(LookupRow::from).toList();
    }

    public record LookupsResponse(List<LookupRow> categories, List<LookupRow> locations, List<LookupRow> units) {
    }

    public record LookupRow(String id, String kind, String code, String label) {
        static LookupRow from(LookupValue value) {
            return new LookupRow(value.id(), value.kind().name(), value.code(), value.label());
        }
    }

    public record LookupWriteRequest(String kind, String label) {
    }

    public record LookupRenameRequest(String label) {
    }
}
