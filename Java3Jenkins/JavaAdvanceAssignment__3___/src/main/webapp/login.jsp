<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Login | Solution</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            background: linear-gradient(135deg, #4a90e2, #357ABD);
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            color: #fff;
            user-select: none;
        }

        .login-container {
            background: rgba(255, 255, 255, 0.1);
            padding: 3rem 2.5rem;
            border-radius: 16px;
            box-shadow: 0 8px 32px rgba(53, 122, 189, 0.4);
            backdrop-filter: blur(8px);
            width: 100%;
            max-width: 400px;
            text-align: center;
            animation: fadeIn 1s ease forwards;
        }

        h2 {
            font-weight: 700;
            margin-bottom: 2rem;
            letter-spacing: 1px;
            text-transform: uppercase;
        }

        label {
            font-weight: 600;
            margin-bottom: 0.3rem;
            display: block;
            text-align: left;
            color: #e0e0e0;
        }

        input {
            border-radius: 10px;
            border: none;
            padding: 12px 15px;
            margin-bottom: 1.5rem;
            width: 100%;
            font-size: 1rem;
            transition: box-shadow 0.3s ease;
        }

        input:focus {
            outline: none;
            box-shadow: 0 0 8px #357ABD;
        }

        button {
            background-color: #357ABD;
            border: none;
            border-radius: 50px;
            padding: 12px;
            width: 100%;
            font-weight: 700;
            font-size: 1.1rem;
            color: #fff;
            cursor: pointer;
            transition: background-color 0.3s ease, transform 0.2s ease;
        }

        button:hover {
            background-color: #255a8c;
            transform: translateY(-3px);
        }

        @keyframes fadeIn {
            from {opacity: 0;}
            to {opacity: 1;}
        }
    </style>
</head>
<body>

<div class="login-container">
    <h2>Login</h2>
    <form method="post" action="login" novalidate>
        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required autocomplete="username" placeholder="Enter username" />

        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required autocomplete="current-password" placeholder="Enter password" />

        <button type="submit">Login</button>
    </form>
</div>

</body>
</html>
