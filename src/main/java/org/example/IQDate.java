package org.example;

import java.util.Date;

public interface IQDate
{
    void setDate(int year, int month, int day) throws QDateException;
    void setDate(Date date) throws QDateException;
    void generateDateInRange(int year_begin, int year_end) throws QDateException;
    Date getDate();
    int getYear();
    int getMonth();
    int getDay();
    int getIntentos();
}
