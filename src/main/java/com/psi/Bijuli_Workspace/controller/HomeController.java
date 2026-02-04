package com.psi.Bijuli_Workspace.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/")
    public String home() {
        return """
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Bijuli Workspace API</title>
                        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
                        <style>
                            * {
                                margin: 0;
                                padding: 0;
                                box-sizing: border-box;
                            }

                            body {
                                min-height: 100vh;
                                display: flex;
                                justify-content: center;
                                align-items: center;
                                background: linear-gradient(135deg, #0f0f0f 0%, #1a1a1a 100%);
                                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                            }

                            .container {
                                text-align: center;
                                color: white;
                            }

                            .icon {
                                font-size: 5rem;
                                margin-bottom: 20px;
                                animation: pulse 2s ease-in-out infinite;
                            }

                            h1 {
                                font-size: 2rem;
                                font-weight: 300;
                                letter-spacing: 2px;
                            }

                            @keyframes pulse {
                                0%, 100% { opacity: 1; transform: scale(1); }
                                50% { opacity: 0.8; transform: scale(1.05); }
                            }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <i class="fas fa-server icon"></i>
                            <h1>Backend is running...</h1>
                        </div>
                    </body>
                    </html>
                """;
    }
}