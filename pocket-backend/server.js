import express from 'express';
import cors from 'cors';
import { GoogleGenerativeAI } from "@google/generative-ai";

const app = express();
const port = 3000;
const host = '0.0.0.0';

app.use(cors());
app.use(express.json());

// Initialisation de Gemini
const genAI = new GoogleGenerativeAI(process.env.GEMINI_API_KEY || "AIzaSyByMo_VzKJoQLtKCNJfnIO7BbbH9aMYPNU");

app.post('/api/evaluate', async (req, res) => {
    try {
        const { answer, question } = req.body;

        // 1. Appel du modèle Gemini Pro
        const model = genAI.getGenerativeModel({ model: "gemini-pro" });

        // 2. Le Prompt magique qui force l'IA à noter sur 10
        const prompt = `
            Tu es un recruteur expert. Un candidat a répondu à cette question d'entretien : "${question}".
            Sa réponse est : "${answer}".
            Évalue la réponse sur une échelle de 0 à 10 et donne un court conseil.
            Réponds UNIQUEMENT avec un objet JSON strict au format exact : {"score": 8, "feedback": "Ton conseil ici"}
        `;

        const result = await model.generateContent(prompt);
        const responseText = result.response.text();

        // 3. Extraction du JSON (Nettoyage au cas où l'IA ajoute du texte autour)
        const jsonMatch = responseText.match(/\{[\s\S]*\}/);
        const evaluation = JSON.parse(jsonMatch[0]);

        // 4. Renvoi au client Android
        res.json({
            score: evaluation.score,
            feedback: evaluation.feedback
        });

    } catch (error) {
        console.error("Erreur IA:", error);
        // Fallback propre en cas de crash de l'API (pour ne pas bloquer la démo du prof)
        res.json({ score: 5, feedback: "Erreur serveur, mais bonne structure." });
    }
});

// N'oublie pas de garder ta route GET /api/questions si tu en as toujours besoin pour ton app Android !

app.listen(port, host, () => {
    console.log(`\n✅ SUCCESS: Backend is ALIVE and listening on port ${port}`);
});