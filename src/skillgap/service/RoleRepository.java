package skillgap.service;

import skillgap.model.Role;
import skillgap.model.Skill;

import java.util.List;
import java.util.Optional;

/** Interface: the web layer depends on this, not on how roles are stored. */
public interface RoleRepository {
    List<Role> findAll();
    Optional<Role> findById(int id);
    Role create(String title, String category, String summary, List<Skill> skills);
}
