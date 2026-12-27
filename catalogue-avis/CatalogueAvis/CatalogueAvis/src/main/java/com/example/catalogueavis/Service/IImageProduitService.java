package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.ImageProduit;

import java.util.List;

public interface IImageProduitService {
    ImageProduit addImageToProduit(ImageProduit image, String idProduit);
    List<ImageProduit> getImagesByProduit(String idProduit);
    ImageProduit deleteImage(String idImage);
}
