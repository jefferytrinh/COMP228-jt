package com.mycompany.lotto;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LottoService
{
    private SecureRandom random = new SecureRandom();

    public String generateNumbers(int min, int max, int quantity)
    {
        List<Integer> numbers = new ArrayList<>();

        while(numbers.size() < quantity)
        {
            int value = random.nextInt(max - min + 1) + min;

            if(!numbers.contains(value))
            {
                numbers.add(value);
            }
        }

        Collections.sort(numbers);

        return numbers.toString()
                .replace("[","")
                .replace("]","");
    }

    public void saveResult(int min, int max, int quantity, String result)
            throws Exception
    {
        String sql =
            "INSERT INTO lotto_results " +
            "(minimum_number, maximum_number, quantity, generated_numbers) " +
            "VALUES (?,?,?,?)";

        try(
            Connection conn = DBConnection.getConnection();

            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, min);
            ps.setInt(2, max);
            ps.setInt(3, quantity);
            ps.setString(4, result);

            ps.executeUpdate();
        }
    }
}