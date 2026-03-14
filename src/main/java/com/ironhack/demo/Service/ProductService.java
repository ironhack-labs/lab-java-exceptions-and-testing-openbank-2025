package com.ironhack.demo.Service;

import com.ironhack.demo.Model.Product;
import com.ironhack.demo.dto.CreatProductRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class ProductService {
 private final  List<Product> products=new ArrayList<>();

 public Product addProduct(CreatProductRequest request){
    Product product=new Product();
      product.setName(request.getName());
     product.setCategory(request.getCategory());
    products.add(product);
 return product;
 }
public List<Product> getAllproducts(){
     return products;
 }
public Product getProductByName(String name){
return products.stream().filter(p -> p.getName().equalsIgnoreCase(name)).findFirst().orElse(null);

}
public Product productUpdate(CreatProductRequest request, String name){
     Product kohneproduct=getProductByName(name);
     if(kohneproduct!=null){
         kohneproduct.setCategory(request.getCategory());
         kohneproduct.setName(request.getName());

     }
return kohneproduct;
    }
public void deleteProduct(String name){
    products.removeIf(p -> p.getName().equalsIgnoreCase(name));
}

public List<Product>getProductByCatogery(String catogery){
     return products.stream().filter(p -> p.getCategory().equalsIgnoreCase(catogery))
             .collect(Collectors.toList());
}

    public List<Product> getProductsByPriceRange(double min, double max) {
        return products.stream()
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .collect(Collectors.toList());
    }
}



