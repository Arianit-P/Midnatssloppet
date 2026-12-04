package org.pvtg10.pvtg10.Repositorys;

import org.pvtg10.pvtg10.Models.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Long> {
}
