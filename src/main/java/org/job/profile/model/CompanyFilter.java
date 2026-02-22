package org.smart.apply.model;

public record CompanyFilter(String search, Boolean active,
                            Boolean ready, Boolean favourite) {
}
