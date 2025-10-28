package org.skypro.skyshop.model;

public record ShopError (String code, String message){

        public ShopError {

            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("Код ошибки не может быть пустым");
            }
            if (message == null || message.isBlank()) {
                throw new IllegalArgumentException("Сооющение ошибки не может быть пустым");
            }
        }
}
