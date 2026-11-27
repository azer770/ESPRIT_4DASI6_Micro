package com.example.catalogueavis.Controllers;

import com.example.catalogueavis.Entities.ImageProduit;
import com.example.catalogueavis.Service.IImageProduitService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/imageProduit")
public class ImageProduitRestController {

    private final IImageProduitService imageProduitService;

    @PostMapping("/ajouterImageEtAffecter/{idProduit}")
    ImageProduit ajouterImageEtAffecter(@RequestBody ImageProduit image, @PathVariable("idProduit") String idProduit) {
        return imageProduitService.addImageToProduit(image, idProduit);
    }

    @GetMapping("/afficherImagesParProduit/{idProduit}")
    List<ImageProduit> afficherImagesParProduit(@PathVariable("idProduit") String idProduit) {
        return imageProduitService.getImagesByProduit(idProduit);
    }

    @DeleteMapping("/supprimerImage/{idImage}")
    ImageProduit supprimerImage(@PathVariable("idImage") String idImage) {
        return imageProduitService.deleteImage(idImage);
    }
}
