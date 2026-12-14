package com.vcn.mail.model;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class EmailFile {

    private String recipient;

    private String subject;

    private String message;

    private MultipartFile file;
}
