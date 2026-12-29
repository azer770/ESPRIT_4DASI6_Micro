package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.ImageProduit;

import java.util.List;

public interface IImageProduitService {
    ImageProduit addImageToProduit(ImageProduit image, String idProduit);
    List<ImageProduit> getImagesByProduit(String idProduit);
    ImageProduit deleteImage(String idImage);
}
