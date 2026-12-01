
import express from "express";
import User from "../models/User.js";
import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import authMiddleware from "../middleware/authMiddleware.js";

const router = express.Router();

// Student Registration
router.post("/register", async (req, res) => {
    try {
        const {
            fullName,
            studentId,
            email,
            course,
            semester,
            password
        } = req.body;

        // Validate required fields
        if (
            !fullName?.trim() ||
            !studentId?.trim() ||
            !email?.trim() ||
            !course?.trim() ||
            semester === undefined ||
            !password
        ) {
            return res.status(400).json({
                message: "All fields are required."
            });
        }

        if (!Number.isInteger(Number(semester)) || Number(semester) < 1) {
            return res.status(400).json({
                message: "Semester must be a valid positive number."
            });
        }

        if (password.length < 8) {
            return res.status(400).json({
                message: "Password must contain at least 8 characters."
            });
        }

        const normalizedStudentId = studentId.trim().toUpperCase();
        const normalizedEmail = email.trim().toLowerCase();

        // Check existing student
        const existingUser = await User.findOne({
            $or: [
                { studentId: normalizedStudentId },
                { email: normalizedEmail }
            ]
        });

        if (existingUser) {
            return res.status(409).json({
                message: "Student ID or email already registered."
            });
        }

        // Create new student
        const user = await User.create({
            fullName: fullName.trim(),
            studentId: normalizedStudentId,
            email: normalizedEmail,
            course: course.trim(),
            semester: Number(semester),
            password
        });

        res.status(201).json({
            message: "Student registered successfully!",
            student: {
                id: user._id,
                fullName: user.fullName,
                studentId: user.studentId,
                email: user.email,
                course: user.course,
                semester: user.semester
            }
        });

    } catch (error) {
        console.error("Registration error:", error);

        res.status(500).json({
            message: "Registration failed. Please try again."
        });
    }
});




// Student Login
router.post("/login", async (req, res) => {
    try {
        const { identifier, password } = req.body;

        if (!identifier?.trim() || !password) {
            return res.status(400).json({
                message: "Student ID/email and password are required."
            });
        }

        // Find student using Student ID or email
        const user = await User.findOne({
            $or: [
                { studentId: identifier.trim().toUpperCase() },
                { email: identifier.trim().toLowerCase() }
            ]
        }).select("+password");

        if (!user) {
            return res.status(401).json({
                message: "Invalid login credentials."
            });
        }

        // Verify password
        const isPasswordValid = await bcrypt.compare(
            password,
            user.password
        );

        if (!isPasswordValid) {
            return res.status(401).json({
                message: "Invalid login credentials."
            });
        }

        // Generate JWT token
        const token = jwt.sign(
            { userId: user._id },
            process.env.JWT_SECRET,
            { expiresIn: "7d" }
        );

        res.status(200).json({
            message: "Login successful!",
            token,
            student: {
                id: user._id,
                fullName: user.fullName,
                studentId: user.studentId,
                email: user.email,
                course: user.course,
                semester: user.semester
            }
        });

    } catch (error) {
        console.error("Login error:", error);

        res.status(500).json({
            message: "Login failed. Please try again."
        });
    }
});



// Get Logged-in Student Profile
router.get("/profile", authMiddleware, async (req, res) => {
    try {
        res.status(200).json({
            message: "Student profile fetched successfully!",
            student: {
                id: req.user._id,
                fullName: req.user.fullName,
                studentId: req.user.studentId,
                email: req.user.email,
                course: req.user.course,
                semester: req.user.semester
            }
        });

    } catch (error) {
        console.error("Profile error:", error);

        res.status(500).json({
            message: "Unable to fetch student profile."
        });
    }
});

export default router;
