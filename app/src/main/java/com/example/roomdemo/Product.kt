package com.example.roomdemo

import androidx.compose.ui.graphics.FilterQuality
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
class Product{
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name="productld")
    var id: Int = 0;
    @ColumnInfo(name = "productName")
    var productName: String = "";
    var quantity: Int = 0
    constructor()
    constructor(productname: String, quantity: Int){
        this.productName = productname;
        this.quantity= quantity;
    }
}