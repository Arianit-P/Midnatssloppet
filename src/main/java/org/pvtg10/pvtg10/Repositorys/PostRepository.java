package org.pvtg10.pvtg10.Repositorys;
import org.pvtg10.pvtg10.Models.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}