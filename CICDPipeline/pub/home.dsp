<html>
<head>
    <title>Name and ID Table</title>
</head>
<body>
    <h1>Enter Input for Namelist Service</h1>

    <!-- Create a form to take input -->
    <form method="post">
        <label for="param1">Name:</label>
        <input type="text" name="name" id="param1" />
        <br/>
        <label for="param2">ID:</label>
        <input type="text" name="ID" id="param2" />
        <br/>
        <input type="submit" value="Submit" />
    </form>

    <!-- Check if form inputs (name or ID) are provided before invoking the service -->
    %ifvar name || ID%
    <h1>Table of Names and IDs</h1>

    %invoke CICDPipeline.services:getNameList%
        %value name ID%

        <!-- Display error message if present -->
        %ifvar error%
            <p style="color: red;">Error: %value error%</p>
        %else%
            <!-- Display the table if there is a list -->
            %ifvar list%
            <table border="1">
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>ID</th>
                    </tr>
                </thead>
                <tbody>
                    %loop list%
                    <tr>
                        <td>%value name%</td>
                        <td>%value ID%</td>
                    </tr>
                    %endloop%
                </tbody>
            </table>
            %else%
                <p>No data available.</p>
            %endifvar%
        %endifvar%
    %endinvoke%
    %endifvar%
</body>
</html>