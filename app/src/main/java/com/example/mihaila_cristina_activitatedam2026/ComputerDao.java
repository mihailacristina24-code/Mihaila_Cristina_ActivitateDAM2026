package com.example.mihaila_cristina_activitatedam2026;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ComputerDao {
    @Insert
    long insert(Computer computer);

    @Query("SELECT * FROM computere")
    List<Computer> getAll();

    @Query("SELECT * FROM computere WHERE marca LIKE '%' || :marca || '%'")
    List<Computer> getByMarca(String marca);

    @Query("SELECT * FROM computere WHERE id = :id")
    Computer getById(int id);

    @Query("SELECT * FROM computere WHERE pret < :pretMax ORDER BY pret")
    List<Computer> getSubPret(double pretMax);

    @Query("SELECT COUNT(*) FROM computere")
    int count();

    @Update
    int update(Computer computer);

    @Delete
    int delete(Computer computer);

    @Query("DELETE FROM computere")
    void deleteAll();
}
