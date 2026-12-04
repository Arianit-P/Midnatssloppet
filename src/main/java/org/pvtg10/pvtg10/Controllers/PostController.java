package org.pvtg10.pvtg10.Controllers;
import org.pvtg10.pvtg10.Models.Post;
import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Services.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/posts")
    public Post createPost(@RequestParam Long userId, @RequestParam String title, @RequestParam String content) {
        // Implementera logik för att hämta användaren från användar-ID
        // För enkelhetens skull antar vi att detta är en administratör
        User author = new User();
        author.setId(userId);
        return postService.createPost(author, title, content);
    }

    @GetMapping("/posts")
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }
}