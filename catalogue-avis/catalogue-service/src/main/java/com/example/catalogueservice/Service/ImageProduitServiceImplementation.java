package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.*;
import com.example.catalogueservice.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ImageProduitServiceImplementation implements IImageProduitService {
    private final ImageProduitRepository imageProduitRepository;
    private final ProduitRepository produitRepository;

    @Override
    public ImageProduit addImageToProduit(ImageProduit image, String idProduit) {
        if (!produitRepository.existsById(idProduit)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + idProduit);
        }
        image.setIdImage(null);
        image.setProduitId(idProduit);
        return imageProduitRepository.save(image);
    }

    @Override
    public List<ImageProduit> getImagesByProduit(String idProduit) {
        return imageProduitRepository.findByProduitId(idProduit);
    }

    @Override
    public ImageProduit deleteImage(String idImage) {
        ImageProduit image = imageProduitRepository.findById(idImage)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image introuvable : " + idImage));
        imageProduitRepository.deleteById(idImage);
        return image;
    }
}
