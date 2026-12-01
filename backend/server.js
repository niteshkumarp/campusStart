
import "dotenv/config";
import express from "express";
import cors from "cors";
import { GoogleGenAI } from "@google/genai";
import mongoose from "mongoose";
import authRoutes from "./routes/authRoutes.js";
const app = express();
const PORT = 5000;

app.use(cors());
app.use(express.json());
app.use("/api/auth", authRoutes);

if (!process.env.GEMINI_API_KEY) {
    console.error("GEMINI_API_KEY is missing from .env");
    process.exit(1);
}

const ai = new GoogleGenAI({
    apiKey: process.env.GEMINI_API_KEY
});

app.get("/", (req, res) => {
    res.json({
        message: "CampusStart AI Backend is running!"
    });
});

app.post("/api/chat", async (req, res) => {
    try {
        const { question } = req.body;

        if (!question || typeof question !== "string" || !question.trim()) {
            return res.status(400).json({
                error: "Please enter a valid question."
            });
        }

        if (question.length > 2000) {
            return res.status(400).json({
                error: "Question must be under 2000 characters."
            });
        }

        const prompt = `
You are CampusStart AI Assistant, a helpful guide for
new university students.

Help students with:
- Campus orientation
- First-week activities
- Student documents
- Library and academic guidance
- General university life

Give clear, friendly and beginner-friendly answers.

Important:
Do not invent university-specific rules, locations,
deadlines, fees or official requirements.
If information is unknown, tell the student to confirm
it with the university administration.

Student question: ${question.trim()}
`;

        const response = await ai.models.generateContent({
            model: "gemini-3.5-flash-lite",
            contents: prompt
        });

        res.json({
            answer: response.text || "Sorry, I could not generate an answer."
        });

    } catch (error) {
        console.error("Gemini API error:", error);

        res.status(500).json({
            error: "AI assistant is temporarily unavailable."
        });
    }
});

// app.listen(PORT, () => {
//     console.log(`CampusStart backend running on port ${PORT}`);
// });
mongoose.connect(process.env.MONGO_URI)
    .then(() => {
        console.log("MongoDB connected successfully!");

        app.listen(PORT, () => {
            console.log(`CampusStart backend running on port ${PORT}`);
        });
    })
    .catch((error) => {
        console.error("MongoDB connection failed:", error.message);
    });
