package com.cinetix.model;

import com.cinetix.exception.AppException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas master Cinema (bioskop/cabang) pada modul Katalog Film dan Bioskop (Shabrina/Sasa).
 * Mengimplementasikan Identifiable dan menjaga encapsulation daftar Studio
 * (getter mengembalikan salinan read-only).
 */
public class Cinema implements Identifiable {

    private String id;
    private String chainName;
    private String branchName;
    private String city;
    private String address;
    private final List<Studio> studios;

    /**
     * Constructor sesuai class diagram tim (4 parameter).
     */
    public Cinema(String id, String chainName, String branchName, String city) {
        this(id, chainName, branchName, city, "");
    }

    /**
     * Overloaded constructor lengkap dengan address (sesuai tabel cinemas pada ERD).
     */
    public Cinema(String id, String chainName, String branchName, String city, String address) {
        setId(id);
        setChainName(chainName);
        setBranchName(branchName);
        setCity(city);
        setAddress(address);
        this.studios = new ArrayList<>();
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new AppException("ID bioskop tidak boleh kosong.", "INVALID_CINEMA_ID");
        }
        this.id = id.trim();
    }

    public String getChainName() {
        return chainName;
    }

    public void setChainName(String chainName) {
        if (chainName == null || chainName.trim().isEmpty()) {
            throw new AppException("Nama jaringan bioskop tidak boleh kosong.", "INVALID_CHAIN_NAME");
        }
        this.chainName = chainName.trim();
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new AppException("Nama cabang bioskop tidak boleh kosong.", "INVALID_BRANCH_NAME");
        }
        this.branchName = branchName.trim();
    }

    /**
     * Nama gabungan untuk kolom name pada tabel cinemas MySQL.
     */
    public String getName() {
        if (branchName.equalsIgnoreCase(chainName)) {
            return chainName;
        }
        return chainName + " " + branchName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new AppException("Kota bioskop tidak boleh kosong.", "INVALID_CITY");
        }
        this.city = city.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address == null) ? "" : address.trim();
    }

    /**
     * Encapsulation: mengembalikan salinan read-only agar list internal tidak bisa dimodifikasi dari luar.
     */
    public List<Studio> getStudios() {
        return Collections.unmodifiableList(new ArrayList<>(studios));
    }

    public void addStudio(Studio studio) {
        if (studio == null) {
            throw new AppException("Studio tidak boleh null.", "INVALID_STUDIO");
        }
        if (findStudioById(studio.getId()) != null) {
            throw new AppException(
                    "Studio dengan ID '" + studio.getId() + "' sudah ada di bioskop " + getName() + ".",
                    "DUPLICATE_STUDIO"
            );
        }
        studio.setCinemaId(this.id);
        this.studios.add(studio);
    }

    public boolean removeStudioById(String studioId) {
        if (studioId == null || studioId.trim().isEmpty()) {
            return false;
        }
        return this.studios.removeIf(s -> s.getId().equals(studioId.trim()));
    }

    public Studio findStudioById(String studioId) {
        if (studioId == null || studioId.trim().isEmpty()) {
            return null;
        }
        String target = studioId.trim();
        for (Studio studio : studios) {
            if (studio.getId().equals(target)) {
                return studio;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%d studio)", id, getName(), city, studios.size());
    }
}
