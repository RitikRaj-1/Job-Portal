package com.ritik.job.mapper;

import com.ritik.job.dto.response.JobCategoryResponse;
import com.ritik.job.modal.JobCategory;

import java.util.List;

public class JobCategoryMapper {

  public static JobCategoryResponse toJobCategoryResponse(JobCategory category, boolean includeSubCategories) {

    List<JobCategoryResponse> subCategories = null;

    if(includeSubCategories && category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
      subCategories = category.getSubCategories().stream()
        .map(subCategory -> toJobCategoryResponse(subCategory, false))
        .toList();
    }

    return JobCategoryResponse.builder()
      .id(category.getId())
      .name(category.getName())
      .slug(category.getSlug())
      .description(category.getDescription())
      .iconUrl(category.getIconUrl())
      .active(category.getActive())
      .parentId(category.getParent() != null ? category.getParent().getId() : null)
      .parentName(category.getParent() != null ? category.getParent().getName() : null)
      .subCategories(subCategories)
      .createdAt(category.getCreatedAt())
      .build();
  }
}
