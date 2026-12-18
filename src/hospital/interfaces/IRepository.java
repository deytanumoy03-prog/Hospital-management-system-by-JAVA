package hospital.interfaces;
import java.util.List;
import java.util.Optional;
/** Generic contract for basic in-memory data operations. */
public interface IRepository<T, ID> { // T: represent the entity type (eg: patient, doctor, appointmant)
void save(T entity);                 // ID: represents entity unique identifier (eg: interger,long)
List<T> findAll();    // Returns a list containing all stored entities. Example: returns all patients in the hospital.
Optional<T> findById(ID id);  // Searches for an entity using its unique ID.Returns Optional containing the entity if found.Otherwise, returns Optional.empty().
void update(ID id, T entity); // Updates an existing entity using its ID.
void delete(ID id);   // Deletes an entity using its unique ID.
}