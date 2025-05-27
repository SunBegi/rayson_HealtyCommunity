package com.health.repository;

import com.health.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tags,Long> {
    // 通过标签名精确查找
    Optional<Tags> findByName(String name);

    // 通过标签模糊查询
    List<Tags> findByNameContainingIgnoreCase(String keyword);

    //批量查询存在的标签
    List<Tags> findByNameIn(Collection<String> names);

}
