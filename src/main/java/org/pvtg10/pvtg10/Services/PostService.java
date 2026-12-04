package org.pvtg10.pvtg10.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.pvtg10.pvtg10.Models.Post;
import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Repositorys.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    public Post createPost(User author, String title, String content) {
        Post post = new Post();
        post.setAuthor(author);
        post.setTitle(title);
        post.setContent(content);
        post.setCreationDate(LocalDateTime.now());
        return postRepository.save(post);
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }
}