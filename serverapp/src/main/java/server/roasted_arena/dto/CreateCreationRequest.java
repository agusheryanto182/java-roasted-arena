package server.roasted_arena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;
import server.roasted_arena.models.Creation;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCreationRequest {

    @NotBlank(message = "ownerName tidak boleh kosong")
    @Size(max = 50, message = "ownerName tidak boleh lebih dari 50 karakter")
    private String ownerName;

    @NotBlank(message = "title tidak boleh kosong")
    @Size(max = 255, message = "title tidak boleh lebih dari 255 karakter")
    private String title;

    @NotBlank(message = "description tidak boleh kosong")
    private String description;

    @URL(message = "cover harus berupa URL yang valid")
    private String cover;

    @URL(message = "link harus berupa URL yang valid")
    private String link;

    public Creation toEntity() {
        Creation creation = new Creation();
        creation.setOwnerName(this.ownerName);
        creation.setTitle(this.title);
        creation.setDescription(this.description);
        creation.setCover(this.cover);
        creation.setLink(this.link);
        return creation;
    }
}