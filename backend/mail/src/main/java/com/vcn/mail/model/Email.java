package com.vcn.mail.model;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
@EqualsAndHashCode
public class Email {

    private String recipient;

    private String subject;

    private String message;
}