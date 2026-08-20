$(document).ready(function(){
    $('.toggle').click(function()
    {
        let visible = $('#nav-pages').attr("data-visible");
        
        if(visible === "false")
        {
            $('#nav-pages').attr("data-visible", "true");
        }
        else
        {
            $('#nav-pages').attr("data-visible", "false");
        }
    });

    $('.gosignup').click(function()
    {
        $('.main').css("display", "none");
        $('.container2').css("display", "block");
    });

});