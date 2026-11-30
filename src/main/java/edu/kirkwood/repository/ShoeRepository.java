package edu.kirkwood.repository;

import edu.kirkwood.model.Shoe;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ShoeRepository extends JpaRepository<Shoe, Integer>, JpaSpecificationExecutor<Shoe> {

    @Override
    @EntityGraph(attributePaths = {"athlete", "brand"})
    Page<Shoe> findAll(Specification<Shoe> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"athlete", "brand", "tags"})
    Optional<Shoe> findWithDetailsById(Integer id);
}
