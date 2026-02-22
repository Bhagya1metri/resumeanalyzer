package com.example.resumeanalyzer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@SpringBootApplication
@RestController
public class ResumeAnalyzerApplication {

    @Autowired
    ResumeRepository resumeRepository;

    public static void main(String[] args) {
        SpringApplication.run(ResumeAnalyzerApplication.class, args);
    }

    @PostMapping(value="/analyze", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String,Object> analyzeResume(@RequestParam("file") MultipartFile file){

        Map<String,Object> response = new HashMap<>();

        try{

            Tika tika = new Tika();
            String text = tika.parseToString(file.getInputStream()).toLowerCase();

            List<String> skills = Arrays.asList(
                    "java","spring","mysql","android","firebase",
                    "html","css","javascript","react","api",
                    "data structures","algorithms"
            );

            List<String> matchedSkills = new ArrayList<>();

            for(String skill : skills){
                if(text.contains(skill)){
                    matchedSkills.add(skill);
                }
            }

            int score = (matchedSkills.size()*100)/skills.size();

            ResumeResult result = new ResumeResult();
            result.setAtsScore(score+"%");
            result.setSkills(String.join(",",matchedSkills));
            resumeRepository.save(result);

            response.put("ATS_Score",score+"%");
            response.put("Matched_Skills",matchedSkills);

        }catch(Exception e){
            response.put("error",e.getMessage());
        }

        return response;
    }
}

@Entity
class ResumeResult{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String atsScore;
    private String skills;

    public Long getId(){ return id; }
    public void setId(Long id){ this.id=id; }

    public String getAtsScore(){ return atsScore; }
    public void setAtsScore(String atsScore){ this.atsScore=atsScore; }

    public String getSkills(){ return skills; }
    public void setSkills(String skills){ this.skills=skills; }
}

interface ResumeRepository extends JpaRepository<ResumeResult,Long>{}