package service;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WindowState {
    private long count;
    private long windowEndMillis;

}