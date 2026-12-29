
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>ColdChain 360 | Dashboard</title>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            background: #f1f5f9;
            color: #172554;
        }

        .header {
            background: #0f172a;
            color: white;
            padding: 22px 35px;
        }

        .container {
            padding: 40px;
        }

        .welcome {
            margin-bottom: 30px;
        }

        .welcome h2 {
            margin-bottom: 10px;
        }

        .cards {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 20px;
        }

        .card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 3px 15px #00000010;
        }

        .card h3 {
            color: #64748b;
            margin-bottom: 15px;
        }

        .card h1 {
            color: #2563eb;
            font-size: 32px;
        }
    </style>
</head>

<body>

    <header class="header">
        <h2>ColdChain 360</h2>
        <p>Smart Supply Chain Management System</p>
    </header>

    <main class="container">

        <section class="welcome">
            <h2>Welcome to ColdChain 360</h2>
            <p>Your supply chain management dashboard.</p>
        </section>

        <section class="cards">

            <div class="card">
                <h3>Total Products</h3>
                <h1>0</h1>
            </div>

            <div class="card">
                <h3>Total Warehouses</h3>
                <h1>0</h1>
            </div>

            <div class="card">
                <h3>Active Orders</h3>
                <h1>0</h1>
            </div>

        </section>

    </main>

</body>
</html>
