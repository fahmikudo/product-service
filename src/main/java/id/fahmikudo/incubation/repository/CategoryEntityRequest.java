package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.common.BaseEntityRequest;
import id.fahmikudo.incubation.common.specification.QueryConfig;
import id.fahmikudo.incubation.common.specification.QueryField;
import id.fahmikudo.incubation.common.specification.QueryOperator;

import java.util.Set;

@QueryConfig(distinct = true)
public class CategoryEntityRequest extends BaseEntityRequest {

    @QueryField
    private Long id;

    @QueryField(operator = QueryOperator.IN)
    private Set<Long> ids;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Set<Long> getIds() {
        return ids;
    }

    public void setIds(Set<Long> ids) {
        this.ids = ids;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
