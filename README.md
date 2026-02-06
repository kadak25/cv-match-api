# AI CV & Job Matching Platform

AI-powered web application that analyzes a user's CV against job descriptions, calculates semantic match score, identifies missing skills, and generates personalized improvement suggestions.

---

## 🚀 Features

- CV Upload (PDF / DOC / DOCX)
- Automatic text extraction
- AI-based semantic matching between CV & Job Description
- Match score calculation (0–100%)
- Missing skill detection
- Personalized improvement suggestions
- JWT Authentication & Authorization
- User-specific CV & analysis history
- Modern dashboard UI

---

## 🧱 Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring Security + JWT
- JPA / Hibernate
- PostgreSQL
- Flyway

### Frontend
- React
- TypeScript
- Axios
- Modern Dark UI

### AI
- Python
- Sentence Embeddings
- Semantic Similarity Matching
- Skill extraction & suggestion engine

---

## ⚙️ Architecture

Client (React)  
→ Spring Boot REST API  
→ AI Microservice (Python)  
→ PostgreSQL  

---

## 🔐 Authentication Flow

- User registers & logs in
- JWT token stored in localStorage
- Token automatically attached to API requests

---

## 📸 Screenshots

<img width="1563" height="933" alt="e72de375-55af-494c-b519-26f10e928ef3" src="https://github.com/user-attachments/assets/5a154531-776b-40d9-9057-62da1a15c5b2" />


---

## 🏁 How to Run

### Backend
bash
mvn spring-boot:run

###Frontend
npm install
npm run dev

💡 Future Improvements

CV optimization suggestions per job

Skill roadmap generator

Multi-language support

PDF CV export

👨‍💻 Author

Mustafa Kadak
