package edu.kirkwood.repository;

import edu.kirkwood.model.ShoeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ShoeModelRepository extends JpaRepository<ShoeModel, Integer> {
    List<ShoeModel> findByShoeIdOrderByReleaseYearDescIdAsc(Integer shoeId);

    /** Every decade (1990, 2000, ...) in which at least one model was released, oldest first. */
    // @Query("select distinct (m.releaseYear / 10) * 10 from ShoeModel m order by 1")
    @Query(value = "SELECT decade FROM fn_get_decades() AS decade", nativeQuery = true)
    List<Integer> findDecades();
}
